package com.generalstore.repository;

import com.generalstore.entity.Category;
import com.generalstore.entity.Enums;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByStatus(Enums.ProductStatus status);
}
