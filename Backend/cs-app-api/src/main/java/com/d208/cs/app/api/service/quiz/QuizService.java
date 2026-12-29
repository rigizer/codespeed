package com.d208.cs.app.api.service.quiz;

import com.d208.cs.app.api.dto.request.quiz.QuizRequestDTO;
import com.d208.cs.app.api.dto.response.quiz.QuizResponseDTO;
import com.d208.cs.app.api.dto.response.quiz.QuizResultResponseDTO;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.entity.quiz.Quiz;
import com.d208.cs.common.entity.quiz.QuizPlayHistory;
import com.d208.cs.common.entity.quiz.QuizSolveHistory;
import com.d208.cs.common.exception.ServiceException;
import com.d208.cs.common.repository.member.MemberRepository;
import com.d208.cs.common.repository.quiz.QuizPlayHistoryRepository;
import com.d208.cs.common.repository.quiz.QuizRepository;
import com.d208.cs.common.repository.quiz.QuizSolveHistoryRepository;
import com.d208.cs.common.util.member.MemberUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static com.d208.cs.common.util.member.MemberUtils.QUIZ_EXP;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class QuizService {
    private static final int QUIZ_COUNT = 10; // 한 번에 출제하는 문제 수

    private final QuizRepository quizRepository;
    private final QuizPlayHistoryRepository quizPlayHistoryRepository;
    private final QuizSolveHistoryRepository quizSolveHistoryRepository;
    private final MemberRepository memberRepository;

    public List<QuizResponseDTO> getRandomQuiz() {
        // 전체 문제 목록 가져오기
        List<QuizResponseDTO> quizList = quizRepository.findRandomQuiz()
                .stream()
                .map(i -> QuizResponseDTO.builder()
                        .id(i.getId())
                        .question(i.getQuestion())
                        .answer(i.isAnswer() ? 1 : 0)
                        .comment(i.getComment())
                        .build()
                ).toList();

        if (quizList.size() < QUIZ_COUNT) {
            throw new ServiceException("데이터베이스에 퀴즈 데이터가 부족해 랜덤 문제를 생성할 수 없습니다");
        }

        return quizList;
    }

    public QuizResultResponseDTO quizResult(Member member, List<QuizRequestDTO> quizData) {
        long distinctQuizzes = quizData.stream().map(QuizRequestDTO::getQuizId).distinct().count();
        if (quizData.size() > QUIZ_COUNT || distinctQuizzes != quizData.size()) {
            throw new ServiceException(HttpStatus.BAD_REQUEST, "퀴즈 결과가 올바르지 않습니다");
        }

        // 동시에 제출해도 경험치가 유실되지 않도록 최신 회원 정보를 잠그고 바꾼다
        member = memberRepository.findByIdForUpdate(member.getId())
                .orElseThrow(() -> new ServiceException(HttpStatus.NOT_FOUND, "회원정보를 찾을 수 없습니다."));
        int currentLevel = member.getLevel();
        int currentExp = member.getExp();

        int correctCnt = 0;

        // quiz play history 저장
        QuizPlayHistory quizPlayHistory = new QuizPlayHistory();
        quizPlayHistory.setMember(member);
        quizPlayHistory = quizPlayHistoryRepository.save(quizPlayHistory);

        for (QuizRequestDTO q: quizData) {
            int memberAnswer = q.getMemberAnswer();

            Quiz quiz = quizRepository.findById(q.getQuizId()).orElseThrow(() -> new ServiceException(HttpStatus.NOT_FOUND, "퀴즈 ID에 해당하는 데이터를 찾을 수 없습니다"));

            boolean isCorrect = quiz.isAnswer() == (memberAnswer == 1 ? true : false);
            if (isCorrect) {
                correctCnt++;
            }

            // quiz solve history 저장
            QuizSolveHistory quizSolveHistory = new QuizSolveHistory();
            quizSolveHistory.setQuiz(quiz);
            quizSolveHistory.setCorrect(isCorrect);
            quizSolveHistory.setQuizPlayHistory(quizPlayHistory);
            quizSolveHistoryRepository.save(quizSolveHistory);
        }

        MemberUtils.setIncreasedExp(member, correctCnt * QUIZ_EXP);

        return QuizResultResponseDTO.builder()
                .correctCnt(correctCnt)
                .expIncrease(correctCnt * QUIZ_EXP)
                .expMax(getExpMax())
                .currentLevel(currentLevel)
                .currentExp(currentExp)
                .build();
    }

    private List<Integer> getExpMax() {
        List<Integer> expMax = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            expMax.add(i * MemberUtils.MULTIPLIER);
        }
        expMax.add(0);
        return expMax;
    }
}
