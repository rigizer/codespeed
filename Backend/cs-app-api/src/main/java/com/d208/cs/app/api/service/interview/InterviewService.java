package com.d208.cs.app.api.service.interview;

import com.d208.cs.app.api.dto.response.interview.InterviewResponseDTO;
import com.d208.cs.common.repository.interview.InterviewPlayHistoryRepository;
import com.d208.cs.common.repository.interview.InterviewRepository;
import com.d208.cs.common.repository.interview.InterviewSolveHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class InterviewService {
    private final InterviewRepository interviewRepository;
    private final InterviewPlayHistoryRepository interviewPlayHistoryRepository;
    private final InterviewSolveHistoryRepository interviewSolveHistoryRepository;

    public List<InterviewResponseDTO> getInterviewList() {
        List<InterviewResponseDTO> interviewList = interviewRepository.findRandomInterview()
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
}
