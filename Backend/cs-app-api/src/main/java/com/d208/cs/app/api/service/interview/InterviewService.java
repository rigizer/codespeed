package com.d208.cs.app.api.service.interview;

import com.d208.cs.app.api.dto.request.interview.InterviewResultRequestDTO;
import com.d208.cs.app.api.dto.response.interview.InterviewPlayResponseDTO;
import com.d208.cs.app.api.dto.response.interview.InterviewResponseDTO;
import com.d208.cs.app.api.dto.response.interview.InterviewResultResponseDTO;
import com.d208.cs.app.api.dto.response.interview.InterviewSolveResponseDTO;
import com.d208.cs.app.api.service.chatgpt.ChatGPTService;
import com.d208.cs.common.entity.interview.Interview;
import com.d208.cs.common.entity.interview.InterviewPlayHistory;
import com.d208.cs.common.entity.interview.InterviewSolveHistory;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.repository.interview.InterviewPlayHistoryRepository;
import com.d208.cs.common.repository.interview.InterviewRepository;
import com.d208.cs.common.repository.interview.InterviewSolveHistoryRepository;
import com.d208.cs.common.repository.member.MemberRepository;
import com.d208.cs.common.util.StringUtils;
import com.d208.cs.common.util.board.BoardUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class InterviewService {
    private final InterviewRepository interviewRepository;
    private final InterviewPlayHistoryRepository interviewPlayHistoryRepository;
    private final InterviewSolveHistoryRepository interviewSolveHistoryRepository;
    private final MemberRepository memberRepository;
    private final ChatGPTService chatGPTService;

    public List<InterviewResponseDTO> getInterviewList() {
        List<Interview> interviews = new ArrayList<>();
        interviews.add(interviewRepository.findById(37).get());
        interviews.add(interviewRepository.findById(45).get());
        interviews.add(interviewRepository.findById(58).get());

        List<InterviewResponseDTO> interviewList = interviews
                .stream()
                .map(i -> InterviewResponseDTO.builder()
                        .questionId(i.getId())
                        .title(i.getTitle())
                        .build()
                ).collect(Collectors.toList());

        if (interviewList.size() < 3) {
            throw new RuntimeException("데이터베이스에 인터뷰 문제 데이터가 부족해 랜덤 문제를 생성할 수 없습니다");
        }

        return interviewList;
    }

    public List<InterviewResultResponseDTO> interviewResult(Member member, List<InterviewResultRequestDTO> interviewData) {
        memberRepository.findById(member.getId()).orElseThrow(() -> {
            throw new NoSuchElementException("존재하지 않는 사용자입니다");
        });

        InterviewPlayHistory interviewPlayHistory = new InterviewPlayHistory();
        interviewPlayHistory.setMember(member);
        interviewPlayHistory = interviewPlayHistoryRepository.save(interviewPlayHistory);

        List<InterviewResultResponseDTO> interviewResultResponse = new ArrayList<>();
        for (InterviewResultRequestDTO interviewResult: interviewData) {
            Interview interview = getInterview(interviewResult.getQuestionId());
            boolean isCorrect = getMemberAnswerIsCorrect(interview.getTitle(), interviewResult.getMemberAnswer());
            String memberAnswer = interviewResult.getMemberAnswer();
            if (memberAnswer.length() >= 500) {
                memberAnswer = memberAnswer.substring(0, 500);
            }

            // 데이터베이스 저장
            InterviewSolveHistory interviewSolveHistory = new InterviewSolveHistory();
            interviewSolveHistory.setInterviewPlayHistory(interviewPlayHistory);
            interviewSolveHistory.setInterview(interview);
            interviewSolveHistory.setMemberAnswer(memberAnswer);
            interviewSolveHistory.setFacialScore(interviewResult.getFacialScore());
            interviewSolveHistory.setCorrect(isCorrect);

            interviewSolveHistoryRepository.save(interviewSolveHistory);

            // 반환할 결과 저장
            interviewResultResponse.add(
                    InterviewResultResponseDTO.builder()
                            .questionId(interviewResult.getQuestionId())
                            .isCorrect(isCorrect)
                            .comment(interview.getContent())
                            .build()
            );
        }

        return interviewResultResponse;
    }

    public Interview getInterview(int interviewId) {
        return interviewRepository.findById(interviewId).orElseThrow(() -> {
            throw new NoSuchElementException("해당하는 인터뷰 질문을 찾을 수 없습니다");
        });
    }

    private boolean getMemberAnswerIsCorrect(String interviewQuestion, String memberAnswer) {
        // 아무런 대답을 하지 않은 경우 chat-gpt를 확인하지 않고 false 반환
        if (StringUtils.isNullOrEmpty(memberAnswer.trim()) == true) {
            return false;
        }

        String chatQuestion = String.format(
                "\"%s\"라는 질문에 대해 \"%s\"라는 답변이 맞는지 아닌지에 대해 네 아니오 만으로 말해줘"
                ,interviewQuestion
                ,memberAnswer
        );

        String chatAnswer = chatGPTService.chatgpt(chatQuestion);

        if (chatAnswer.contains("네") || chatAnswer.contains("예")) {
            return true;
        } else if (chatAnswer.contains("아니오") || chatAnswer.contains("아니요")) {
            return false;
        } else {
            return false;
        }
    }

    public Page<InterviewPlayResponseDTO> getInterviewHistory(Member member, int page, int rowPerPage) {
        memberRepository.findById(member.getId()).orElseThrow(() -> {
            throw new NoSuchElementException("존재하지 않는 사용자입니다");
        });

        return interviewPlayHistoryRepository.findAllByMember(
                member
                ,BoardUtils.pageRequestInit(
                        page
                        ,rowPerPage
                        ,BoardUtils.SORT_BY_ID
                        ,BoardUtils.ORDER_BY_DESC
                )
        ).map(interviewPlay -> InterviewPlayResponseDTO.builder()
                .interviewPlayId(interviewPlay.getId())
                .createdAt(interviewPlay.getCreatedAt())
                .solve(getInterviewSolveHistory(interviewPlay.getId()))
                .build()
        );
    }

    private List<InterviewSolveResponseDTO> getInterviewSolveHistory(int interviewPlayId) {
        return interviewSolveHistoryRepository.findAllByInterviewPlayHistory_Id(interviewPlayId)
                .stream().map(i -> InterviewSolveResponseDTO.builder()
                        .interviewId(i.getInterview().getId())
                        .facialScore(i.getFacialScore())
                        .isCorrect(i.isCorrect())
                        .build()
                ).collect(Collectors.toList());
    }
}
