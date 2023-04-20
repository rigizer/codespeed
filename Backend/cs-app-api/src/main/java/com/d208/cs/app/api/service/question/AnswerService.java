package com.d208.cs.app.api.service.question;

import com.d208.cs.app.api.service.BaseBoardService;
import com.d208.cs.common.dto.request.question.AnswerRequestDTO;
import com.d208.cs.common.entity.question.Answer;
import com.d208.cs.common.entity.question.Question;
import com.d208.cs.common.repository.question.AnswerRepository;
import com.d208.cs.common.repository.question.QuestionRepository;
import com.d208.cs.common.util.board.BoardUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class AnswerService implements BaseBoardService {
    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;

    public Page<Answer> getList(int categoryId, int page, int rowPerPage) {
        try {
            Page<Answer> answers = answerRepository.findAll(
                categoryId
                ,BoardUtils.pageRequestInit(
                    page
                    ,rowPerPage
                    ,BoardUtils.SORT_BY_LIKE
                    ,BoardUtils.ORDER_BY_DESC
                )
            );

            return answers;
        } catch (RuntimeException e) {
            throw new RuntimeException("글 목록 조회이(가) 실패했습니다");
        }
    }

    @Override
    public Answer getDetail(int id) {
        Answer answer = answerRepository.findById(id).orElseThrow(() -> {
            throw new NullPointerException("존재하지 않는 게시물입니다");
        });

        if (answer.isDeleted()) {
            throw new RuntimeException("삭제된 게시물입니다");
        }

        return answer;
    }

    @Override
    public <T> int insert(T board) {
        if (board instanceof AnswerRequestDTO == false) {
            throw new TypeMismatchException("올바른 타입이(가) 아닙니다", AnswerRequestDTO.class);
        }

        AnswerRequestDTO data = (AnswerRequestDTO) board;

        try {
            Answer answer = new Answer();
            answer.setContent(data.getContent());
            answer.setMember(null);
            answer.setDeleted(BoardUtils.BOARD_DELETE_STATUS_FALSE);

            answer = answerRepository.save(answer);

            return answer.getId();
        } catch (RuntimeException e) {
            throw new RuntimeException("글 저장이(가) 실패했습니다");
        }
    }

    @Override
    public <T> int update(T board) {
        if (board instanceof AnswerRequestDTO == false) {
            throw new TypeMismatchException("올바른 타입이(가) 아닙니다", AnswerRequestDTO.class);
        }

        AnswerRequestDTO data = (AnswerRequestDTO) board;
        Answer answer = answerRepository.findById(data.getAnswerId()).orElseThrow(() -> {
            throw new NullPointerException("존재하지 않는 게시물입니다");
        });

        try {
            answer.setContent(data.getContent());

            answerRepository.save(answer);

            return answer.getId();
        } catch (RuntimeException e) {
            throw new RuntimeException("글 수정이(가) 실패했습니다");
        }
    }

    @Override
    public void delete(int id) {
        Answer answer = answerRepository.findById(id).orElseThrow(() -> {
            throw new NullPointerException("존재하지 않는 게시물입니다");
        });

        try {
            answer.setDeleted(BoardUtils.BOARD_DELETE_STATUS_TRUE);
            answerRepository.save(answer);
        } catch (RuntimeException e) {
            throw new RuntimeException("글 삭제이(가) 실패했습니다");
        }
    }

    public Answer bestAnswer(int questionId) {
        questionRepository.findById(questionId).orElseThrow(() -> {
            throw new NullPointerException("존재하지 않는 게시물입니다");
        });

        try {
            return answerRepository.bestAnswer(questionId);
        } catch (RuntimeException e) {
            throw new RuntimeException("베스트 답변 조회 중 오류가 발생했습니다");
        }
    }
}
