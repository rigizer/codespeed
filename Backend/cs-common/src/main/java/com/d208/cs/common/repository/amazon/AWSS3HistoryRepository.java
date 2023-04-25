package com.d208.cs.common.repository.amazon;

import com.d208.cs.common.entity.amazon.AWSS3History;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AWSS3HistoryRepository extends JpaRepository<AWSS3History, Integer> {

}
