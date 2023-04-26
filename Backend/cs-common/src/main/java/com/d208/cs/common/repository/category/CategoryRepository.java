package com.d208.cs.common.repository.category;

import com.d208.cs.common.entity.category.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Integer> {
    // 카테고리 조회 (ID 오름차순)
    @Query("SELECT DISTINCT c.id FROM Category c")
    List<Category> findAll();
}
