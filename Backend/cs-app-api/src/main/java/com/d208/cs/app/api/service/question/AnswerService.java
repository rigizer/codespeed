package com.d208.cs.app.api.service.question;

import com.d208.cs.app.api.dto.response.question.AnswerResponseDTO;
import com.d208.cs.app.api.service.BaseBoardService;
import com.d208.cs.app.api.dto.request.question.AnswerRequestDTO;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.entity.question.Answer;
import com.d208.cs.common.entity.question.AnswerLike;
import com.d208.cs.common.entity.question.Question;
import com.d208.cs.common.exception.ServiceException;
import com.d208.cs.common.repository.member.MemberRepository;
import com.d208.cs.common.repository.question.AnswerLikeRepository;
import com.d208.cs.common.repository.question.AnswerRepository;
import com.d208.cs.common.repository.question.IdCount;
import com.d208.cs.common.repository.question.QuestionRepository;
import com.d208.cs.common.util.board.BoardUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class AnswerService implements BaseBoardService {
    private final AnswerRepository answerRepository;
    private final AnswerLikeRepository answerLikeRepository;
    private final QuestionRepository questionRepository;
    private final MemberRepository memberRepository;

    public Page<AnswerResponseDTO> getList(Member member, int questionId, int page, int rowPerPage) {
        questionRepository.findById(questionId).orElseThrow(() -> new ServiceException("존재하지 않는 게시물입니다"));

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

            return new PageImpl<>(toResponses(answers.getContent(), member), answers.getPageable(), answers.getTotalElements());
        } catch (RuntimeException e) {
            throw new ServiceException("글 목록 조회이(가) 실패했습니다", e);
        }
    }

    /** 답변마다 따로 조회하지 않도록 좋아요를 한 번에 가져온다. */
    private List<AnswerResponseDTO> toResponses(List<Answer> answers, Member member) {
        if (answers.isEmpty()) {
            return List.of();
        }
        Map<Integer, Integer> likeCounts = IdCount.toMap(answerLikeRepository.countByAnswers(answers));
        Set<Integer> liked = answerLikeRepository.findAnswerIdsByMember(answers, member);

        return answers.stream()
                .map(answer -> AnswerResponseDTO.builder()
                        .id(answer.getId())
                        .isWriter(answer.getMember().getId() == member.getId())
                        .memberNickname(answer.getMember().getNickname())
                        .profileImg(answer.getMember().getProfileImg())
                        .questionId(answer.getQuestion().getId())
                        .content(answer.getContent())
                        .isDeleted(answer.isDeleted())
                        .likeCnt(likeCounts.getOrDefault(answer.getId(), 0))
                        .isLike(liked.contains(answer.getId()))
                        .build())
                .toList();
    }

    @Override
    public AnswerResponseDTO getDetail(Member member, int id) {
        Answer answer = answerRepository.findById(id).orElseThrow(() -> new ServiceException("존재하지 않는 게시물입니다"));

        if (answer.isDeleted()) {
            throw new ServiceException("삭제된 게시물입니다");
        }

        return toResponses(List.of(answer), member).getFirst();
    }

    @Override
    public <T> int insert(Member member, T board) {
        if (!(board instanceof AnswerRequestDTO data)) {
            throw new TypeMismatchException("올바른 타입이(가) 아닙니다", AnswerRequestDTO.class);
        }

        try {
            Question question = questionRepository.findById(data.getQuestionId()).orElseThrow(() -> new ServiceException(HttpStatus.NOT_FOUND, "존재하지 않는 질문입니다"));

            Answer answer = new Answer();
            answer.setMember(member);
            answer.setQuestion(question);
            answer.setContent(data.getContent());

            answer = answerRepository.save(answer);

            return answer.getId();
        } catch (RuntimeException e) {
            throw new ServiceException("글 저장이(가) 실패했습니다", e);
        }
    }

    @Override
    public <T> int update(Member member, T board) {
        if (!(board instanceof AnswerRequestDTO data)) {
            throw new TypeMismatchException("올바른 타입이(가) 아닙니다", AnswerRequestDTO.class);
        }
        Answer answer = answerRepository.findById(data.getAnswerId()).orElseThrow(() -> new ServiceException("존재하지 않는 게시물입니다"));
        if (member.getId() != answer.getMember().getId()) {
            throw new ServiceException("작성자가 아닙니다");
        }

        try {
            answer.setContent(data.getContent());

            answerRepository.save(answer);

            return answer.getId();
        } catch (RuntimeException e) {
            throw new ServiceException("글 수정이(가) 실패했습니다", e);
        }
    }

    @Override
    public void delete(Member member, int id) {
        Answer answer = answerRepository.findById(id).orElseThrow(() -> new ServiceException("존재하지 않는 게시물입니다"));
        if (member.getId() != answer.getMember().getId()) {
            throw new ServiceException("작성자가 아닙니다");
        }

        try {
            answerRepository.delete(answer);
        } catch (RuntimeException e) {
            throw new ServiceException("글 삭제이(가) 실패했습니다", e);
        }
    }

    public AnswerResponseDTO bestAnswer(Member member, int questionId) {
        questionRepository.findById(questionId).orElseThrow(() -> new ServiceException("존재하지 않는 게시물입니다"));

        Optional<Answer> answer = answerRepository.bestAnswer(questionId);
        if (answer.isPresent() == false) {
            return null;
        }

        if (answer.get().isDeleted()) {
            throw new ServiceException("삭제된 게시물입니다");
        }

        return toResponses(List.of(answer.get()), member).getFirst();
    }

    public boolean answerLike(Member member, int id) {
        memberRepository.findByIdForUpdate(member.getId()); // 연속으로 눌러도 중복 저장되지 않도록 차례로 처리
        Answer answer = answerRepository.findById(id).orElseThrow(() -> new ServiceException("존재하지 않는 게시물입니다"));

        if (answer.isDeleted()) {
            throw new ServiceException("삭제된 게시물입니다");
        }

        List<AnswerLike> likes = answerLikeRepository.findAllByAnswerAndMember(answer, member);
        if (!likes.isEmpty()) {
            answerLikeRepository.deleteAll(likes);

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
