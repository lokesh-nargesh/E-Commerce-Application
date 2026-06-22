package com.generalstore.repository;

import com.generalstore.entity.Enums;
import com.generalstore.entity.SubCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubCategoryRepository extends JpaRepository<SubCategory, Long> {
    List<SubCategory> findByCategoryIdAndStatus(Long categoryId, Enums.ProductStatus status);
}
