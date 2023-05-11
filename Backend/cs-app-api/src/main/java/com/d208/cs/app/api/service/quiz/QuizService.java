package com.d208.cs.app.api.service.quiz;

import com.d208.cs.app.api.dto.request.quiz.QuizRequestDTO;
import com.d208.cs.app.api.dto.response.quiz.QuizResponseDTO;
import com.d208.cs.app.api.dto.response.quiz.QuizResultResponseDTO;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.entity.quiz.Quiz;
import com.d208.cs.common.repository.member.MemberRepository;
import com.d208.cs.common.repository.quiz.QuizRepository;
import com.d208.cs.common.util.member.MemberUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.d208.cs.common.util.member.MemberUtils.QUIZ_EXP;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class QuizService {
    private final QuizRepository quizRepository;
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
                ).collect(Collectors.toList());

        if (quizList.size() < 10) {
            throw new RuntimeException("데이터베이스에 퀴즈 데이터가 부족해 랜덤 문제를 생성할 수 없습니다");
        }

        return quizList;
    }

    public QuizResultResponseDTO quizResult(Member member, List<QuizRequestDTO> quizData) {
        int currentLevel = member.getLevel();
        int currentExp = member.getExp();

        AtomicInteger correctCnt = new AtomicInteger();
        AtomicInteger expIncrease = new AtomicInteger();

        quizData.forEach(i -> {
            int memberAnswer = i.getMemberAnswer();
            if (memberAnswer != 2) {
                Quiz quiz = quizRepository.findById(i.getQuizId()).orElseThrow(() -> {
                    throw new NoSuchElementException("퀴즈 ID에 해당하는 데이터를 찾을 수 없습니다");
                });

                if (quiz.isAnswer() == (memberAnswer == 1 ? true : false)) {
                    correctCnt.getAndIncrement();
                    expIncrease.getAndIncrement();
                }
            }
        });

        MemberUtils.setIncreasedExp(member, QUIZ_EXP * correctCnt.get());
        memberRepository.save(member);

        return QuizResultResponseDTO.builder()
                .correctCnt(correctCnt.get())
                .expIncrease(expIncrease.get())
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
