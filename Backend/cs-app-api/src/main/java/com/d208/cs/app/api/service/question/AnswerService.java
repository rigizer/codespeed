package com.d208.cs.app.api.service.question;

import com.d208.cs.app.api.dto.response.question.AnswerResponseDTO;
import com.d208.cs.app.api.service.BaseBoardService;
import com.d208.cs.app.api.dto.request.question.AnswerRequestDTO;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.entity.question.Answer;
import com.d208.cs.common.entity.question.AnswerLike;
import com.d208.cs.common.entity.question.Question;
import com.d208.cs.common.repository.question.AnswerLikeRepository;
import com.d208.cs.common.repository.question.AnswerRepository;
import com.d208.cs.common.repository.question.QuestionRepository;
import com.d208.cs.common.util.board.BoardUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.Optional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class AnswerService implements BaseBoardService {
    private final AnswerRepository answerRepository;
    private final AnswerLikeRepository answerLikeRepository;
    private final QuestionRepository questionRepository;

    public Page<AnswerResponseDTO> getList(Member member, int questionId, int page, int rowPerPage) {
        questionRepository.findById(questionId).orElseThrow(() -> {
            throw new NullPointerException("존재하지 않는 게시물입니다");
        });

        try {
            Page<Answer> answers = answerRepository.findAllByQuestion_Id(
                questionId
                ,BoardUtils.pageRequestInit(
                    page
                    ,rowPerPage
                    ,BoardUtils.SORT_BY_LIKE
                    ,BoardUtils.ORDER_BY_DESC
                )
            );

            return answers.map(answer -> {
                int likeCnt = Long.valueOf(answerLikeRepository.countByAnswer(answer)).intValue();
                Optional<AnswerLike> answerLike = answerLikeRepository.findByAnswerAndMember(answer, member);

                return AnswerResponseDTO.builder()
                        .id(answer.getId())
                        .isWriter(answer.getMember().getId() == member.getId())
                        .memberNickname(answer.getMember().getNickname())
                        .profileImg(answer.getMember().getProfileImg())
                        .questionId(answer.getQuestion().getId())
                        .content(answer.getContent())
                        .isDeleted(answer.isDeleted())
                        .likeCnt(likeCnt)
                        .isLike(answerLike.isPresent())
                        .build();
            });
        } catch (RuntimeException e) {
            throw new RuntimeException("글 목록 조회이(가) 실패했습니다");
        }
    }

    @Override
    public AnswerResponseDTO getDetail(Member member, int id) {
        Answer answer = answerRepository.findById(id).orElseThrow(() -> {
            throw new NullPointerException("존재하지 않는 게시물입니다");
        });

        if (answer.isDeleted()) {
            throw new RuntimeException("삭제된 게시물입니다");
        }

        int likeCnt = Long.valueOf(answerLikeRepository.countByAnswer(answer)).intValue();
        Optional<AnswerLike> answerLike = answerLikeRepository.findByAnswerAndMember(answer, member);

        return AnswerResponseDTO.builder()
                .id(answer.getId())
                .isWriter(answer.getMember().getId() == member.getId())
                .memberNickname(answer.getMember().getNickname())
                .profileImg(answer.getMember().getProfileImg())
                .questionId(answer.getQuestion().getId())
                .content(answer.getContent())
                .isDeleted(answer.isDeleted())
                .likeCnt(likeCnt)
                .isLike(answerLike.isPresent())
                .build();
    }

    @Override
    public <T> int insert(Member member, T board) {
        if (board instanceof AnswerRequestDTO == false) {
            throw new TypeMismatchException("올바른 타입이(가) 아닙니다", AnswerRequestDTO.class);
        }

        AnswerRequestDTO data = (AnswerRequestDTO) board;

        try {
            Question question = questionRepository.findById(data.getQuestionId()).orElseThrow(() -> {
               throw new NoSuchElementException("존재하지 않는 질문입니다");
            });

            Answer answer = new Answer();
            answer.setMember(member);
            answer.setQuestion(question);
            answer.setContent(data.getContent());

            answer = answerRepository.save(answer);

            return answer.getId();
        } catch (RuntimeException e) {
            throw new RuntimeException("글 저장이(가) 실패했습니다");
        }
    }

    @Override
    public <T> int update(Member member, T board) {
        if (board instanceof AnswerRequestDTO == false) {
            throw new TypeMismatchException("올바른 타입이(가) 아닙니다", AnswerRequestDTO.class);
        }

        AnswerRequestDTO data = (AnswerRequestDTO) board;
        Answer answer = answerRepository.findById(data.getAnswerId()).orElseThrow(() -> {
            throw new NullPointerException("존재하지 않는 게시물입니다");
        });
        if (member.getId() != answer.getMember().getId()) {
            throw new RuntimeException("작성자가 아닙니다");
        }

        try {
            answer.setContent(data.getContent());

            answerRepository.save(answer);

            return answer.getId();
        } catch (RuntimeException e) {
            throw new RuntimeException("글 수정이(가) 실패했습니다");
        }
    }

    @Override
    public void delete(Member member, int id) {
        Answer answer = answerRepository.findById(id).orElseThrow(() -> {
            throw new NullPointerException("존재하지 않는 게시물입니다");
        });
        if (member.getId() != answer.getMember().getId()) {
            throw new RuntimeException("작성자가 아닙니다");
        }

        try {
            answerRepository.delete(answer);
        } catch (RuntimeException e) {
            throw new RuntimeException("글 삭제이(가) 실패했습니다");
        }
    }

    public AnswerResponseDTO bestAnswer(Member member, int questionId) {
        questionRepository.findById(questionId).orElseThrow(() -> {
            throw new NullPointerException("존재하지 않는 게시물입니다");
        });

        Optional<Answer> answer = answerRepository.bestAnswer(questionId);
        if (answer.isPresent() == false) {
            return null;
        }

        if (answer.get().isDeleted()) {
            throw new RuntimeException("삭제된 게시물입니다");
        }

        int likeCnt = Long.valueOf(answerLikeRepository.countByAnswer(answer.get())).intValue();
        Optional<AnswerLike> answerLike = answerLikeRepository.findByAnswerAndMember(answer.get(), member);

        return AnswerResponseDTO.builder()
                .id(answer.get().getId())
                .isWriter(answer.get().getMember().getId() == member.getId())
                .memberNickname(answer.get().getMember().getNickname())
                .profileImg(answer.get().getMember().getProfileImg())
                .questionId(answer.get().getQuestion().getId())
                .content(answer.get().getContent())
                .isDeleted(answer.get().isDeleted())
                .likeCnt(likeCnt)
                .isLike(answerLike.isPresent())
                .build();
    }

    public boolean answerLike(Member member, int id) {
        Answer answer = answerRepository.findById(id).orElseThrow(() -> {
           throw new NullPointerException("존재하지 않는 게시물입니다");
        });

        if (answer.isDeleted()) {
            throw new RuntimeException("삭제된 게시물입니다");
        }

        Optional<AnswerLike> like = answerLikeRepository.findByAnswerAndMember(answer, member);
        if (like.isPresent()) {
            answerLikeRepository.delete(like.get());

            return false;
        } else {
            AnswerLike answerLike = new AnswerLike();
            answerLike.setMember(member);
            answerLike.setAnswer(answer);
            answerLikeRepository.save(answerLike);

            return true;
        }
    }
}
