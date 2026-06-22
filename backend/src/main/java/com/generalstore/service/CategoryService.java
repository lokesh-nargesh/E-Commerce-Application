package com.generalstore.service;

import com.generalstore.dto.CategoryDTO;
import com.generalstore.dto.SubCategoryDTO;

import java.util.List;

public interface CategoryService {
    List<CategoryDTO> getAllCategories();
    CategoryDTO getCategoryById(Long id);
    CategoryDTO createCategory(CategoryDTO categoryDTO);
    CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO);
    void deleteCategory(Long id);

    List<SubCategoryDTO> getSubCategories(Long categoryId);
    SubCategoryDTO createSubCategory(Long categoryId, SubCategoryDTO subCategoryDTO);
    SubCategoryDTO updateSubCategory(Long subCategoryId, SubCategoryDTO subCategoryDTO);
    void deleteSubCategory(Long subCategoryId);
}
