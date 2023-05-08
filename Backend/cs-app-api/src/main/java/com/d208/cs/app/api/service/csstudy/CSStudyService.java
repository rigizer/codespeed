package com.d208.cs.app.api.service.csstudy;

import com.d208.cs.app.api.dto.response.csstudy.CSStudyResponseDTO;
import com.d208.cs.common.entity.interview.Interview;
import com.d208.cs.common.repository.category.CategoryRepository;
import com.d208.cs.common.repository.interview.InterviewRepository;
import com.d208.cs.common.util.board.BoardUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class CSStudyService {
    private final InterviewRepository interviewRepository;
    private final CategoryRepository categoryRepository;

    public Page<CSStudyResponseDTO> getCSStudyList(int categoryId, int page, int rowPerPage) {
        categoryRepository.findById(categoryId).orElseThrow(() -> {
           throw new NoSuchElementException("존재하지 않는 카테고리 ID 입니다");
        });

        Page<Interview> interviews = interviewRepository.findAllByCategory_Id(
            categoryId
            ,BoardUtils.pageRequestInit(
                page
                ,rowPerPage
                ,BoardUtils.SORT_BY_ID
                ,BoardUtils.ORDER_BY_ASC
            )
        );

        return interviews.map(interview -> CSStudyResponseDTO.builder()
                .title(interview.getTitle())
                .content(interview.getContent())
                .build()
        );
    }
}
