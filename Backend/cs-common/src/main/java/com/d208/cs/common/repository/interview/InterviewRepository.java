package com.d208.cs.common.repository.interview;

import com.d208.cs.common.entity.interview.Interview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewRepository extends JpaRepository<Interview, Integer> {
    @Query(value = "SELECT * FROM interview ORDER BY RAND() LIMIT 3", nativeQuery = true)
    List<Interview> findRandomInterview();

    boolean existsByTitle(String title);

    Page<Interview> findAllByCategory_Id(int categoryId, Pageable pageable);
}
