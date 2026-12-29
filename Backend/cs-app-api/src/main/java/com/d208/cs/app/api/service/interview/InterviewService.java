package com.d208.cs.app.api.service.interview;

import com.d208.cs.app.api.dto.request.interview.InterviewResultRequestDTO;
import com.d208.cs.app.api.dto.response.interview.InterviewPlayResponseDTO;
import com.d208.cs.app.api.dto.response.interview.InterviewResponseDTO;
import com.d208.cs.app.api.dto.response.interview.InterviewResultResponseDTO;
import com.d208.cs.app.api.dto.response.interview.InterviewSolveResponseDTO;
import com.d208.cs.app.api.service.chatgpt.ChatGPTService;
import com.d208.cs.app.api.service.limit.RateLimiter;
import com.d208.cs.common.entity.interview.Interview;
import com.d208.cs.common.entity.interview.InterviewPlayHistory;
import com.d208.cs.common.entity.interview.InterviewSolveHistory;
import com.d208.cs.common.entity.member.Member;
import com.d208.cs.common.exception.ServiceException;
import com.d208.cs.common.repository.interview.InterviewPlayHistoryRepository;
import com.d208.cs.common.repository.interview.InterviewRepository;
import com.d208.cs.common.repository.interview.InterviewSolveHistoryRepository;
import com.d208.cs.common.repository.member.MemberRepository;
import com.d208.cs.common.util.board.BoardUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InterviewService {
    private final InterviewRepository interviewRepository;
    private final InterviewPlayHistoryRepository interviewPlayHistoryRepository;
    private final InterviewSolveHistoryRepository interviewSolveHistoryRepository;
    private final MemberRepository memberRepository;
    private final ChatGPTService chatGPTService;
    private final RateLimiter rateLimiter;
    private final TransactionTemplate transactionTemplate;

    @Value("${interview.max-answers}")
    private int MAX_ANSWERS;

    @Value("${interview.max-answer-length}")
    private int MAX_ANSWER_LENGTH;

    @Value("${rate-limit.interview.limit}")
    private int LIMIT;

    @Value("${rate-limit.interview.window}")
    private Duration LIMIT_WINDOW;

    public List<InterviewResponseDTO> getInterviewList() {
        List<InterviewResponseDTO> interviewList = interviewRepository.findRandomInterview()
                .stream()
                .map(i -> InterviewResponseDTO.builder()
                        .questionId(i.getId())
                        .title(i.getTitle())
                        .build()
                ).toList();

        if (interviewList.size() < 3) {
            throw new ServiceException("데이터베이스에 인터뷰 문제 데이터가 부족해 랜덤 문제를 생성할 수 없습니다");
        }

        return interviewList;
    }

    /** 외부 API를 호출하는 동안 DB 연결을 잡고 있지 않도록, 채점을 모두 마친 뒤 결과를 한 번에 저장한다. */
    public List<InterviewResultResponseDTO> interviewResult(Member member, List<InterviewResultRequestDTO> interviewData) {
        rateLimiter.check("interview", member.getId(), LIMIT, LIMIT_WINDOW);

        // 앱은 면접을 다시 시작하면 지난 답변까지 앞에 붙여 보내므로 마지막 답변들만 채점한다
        List<Graded> results = interviewData
                .subList(Math.max(0, interviewData.size() - MAX_ANSWERS), interviewData.size())
                .stream()
                .map(this::grade)
                .toList();

        transactionTemplate.executeWithoutResult(status -> save(member, results));

        return results.stream()
                .map(result -> InterviewResultResponseDTO.builder()
                        .questionId(result.interview().getId())
                        .isCorrect(result.isCorrect())
                        .comment(result.interview().getContent())
                        .build()
                ).toList();
    }

    private record Graded(Interview interview, String answer, int facialScore, boolean isCorrect) {
    }

    private Graded grade(InterviewResultRequestDTO request) {
        Interview interview = getInterview(request.getQuestionId());
        String answer = request.getMemberAnswer() == null ? "" : request.getMemberAnswer();
        if (answer.length() > MAX_ANSWER_LENGTH) {
            answer = answer.substring(0, MAX_ANSWER_LENGTH);
        }

        // 아무런 대답을 하지 않은 경우 chat-gpt를 확인하지 않고 오답 처리
        boolean isCorrect = !answer.isBlank() && chatGPTService.isCorrectAnswer(interview.getTitle(), answer);
        return new Graded(interview, answer, request.getFacialScore(), isCorrect);
    }

    private void save(Member member, List<Graded> results) {
        InterviewPlayHistory interviewPlayHistory = new InterviewPlayHistory();
        interviewPlayHistory.setMember(member);
        interviewPlayHistoryRepository.save(interviewPlayHistory);

        for (Graded result : results) {
            InterviewSolveHistory interviewSolveHistory = new InterviewSolveHistory();
            interviewSolveHistory.setInterviewPlayHistory(interviewPlayHistory);
            interviewSolveHistory.setInterview(result.interview());
            interviewSolveHistory.setMemberAnswer(result.answer());
            interviewSolveHistory.setFacialScore(result.facialScore());
            interviewSolveHistory.setCorrect(result.isCorrect());

            interviewSolveHistoryRepository.save(interviewSolveHistory);
        }
    }

    public Interview getInterview(int interviewId) {
        return interviewRepository.findById(interviewId).orElseThrow(() -> new ServiceException(HttpStatus.NOT_FOUND, "해당하는 인터뷰 질문을 찾을 수 없습니다"));
    }

    @Transactional(readOnly = true)
    public Page<InterviewPlayResponseDTO> getInterviewHistory(Member member, int page, int rowPerPage) {
        memberRepository.findById(member.getId()).orElseThrow(() -> new ServiceException(HttpStatus.NOT_FOUND, "존재하지 않는 사용자입니다"));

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
                ).toList();
    }
}
