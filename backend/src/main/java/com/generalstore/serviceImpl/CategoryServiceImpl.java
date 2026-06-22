package com.generalstore.serviceImpl;

import com.generalstore.dto.CategoryDTO;
import com.generalstore.dto.SubCategoryDTO;
import com.generalstore.entity.Category;
import com.generalstore.entity.Enums;
import com.generalstore.entity.SubCategory;
import com.generalstore.exception.ResourceNotFoundException;
import com.generalstore.repository.CategoryRepository;
import com.generalstore.repository.SubCategoryRepository;
import com.generalstore.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SubCategoryRepository subCategoryRepository;

    private CategoryDTO convertToCategoryDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
        dto.setImageUrl(category.getImageUrl());
        dto.setStatus(category.getStatus().name());
        if (category.getSubCategories() != null) {
            dto.setSubCategories(category.getSubCategories().stream()
                    .map(this::convertToSubCategoryDTO)
                    .collect(Collectors.toList()));
        }
        return dto;
    }

    private SubCategoryDTO convertToSubCategoryDTO(SubCategory subCategory) {
        SubCategoryDTO dto = new SubCategoryDTO();
        dto.setId(subCategory.getId());
        dto.setCategoryId(subCategory.getCategory().getId());
        dto.setName(subCategory.getName());
        dto.setDescription(subCategory.getDescription());
        dto.setStatus(subCategory.getStatus().name());
        return dto;
    }

    @Override
    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(this::convertToCategoryDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CategoryDTO getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        return convertToCategoryDTO(category);
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        Category category = new Category();
        category.setName(categoryDTO.getName());
        category.setDescription(categoryDTO.getDescription());
        category.setImageUrl(categoryDTO.getImageUrl());
        category.setStatus(Enums.ProductStatus.ACTIVE);
        Category saved = categoryRepository.save(category);
        return convertToCategoryDTO(saved);
    }

    @Override
    public CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        category.setName(categoryDTO.getName());
        category.setDescription(categoryDTO.getDescription());
        category.setImageUrl(categoryDTO.getImageUrl());
        if (categoryDTO.getStatus() != null) {
            category.setStatus(Enums.ProductStatus.valueOf(categoryDTO.getStatus().toUpperCase()));
        }
        Category updated = categoryRepository.save(category);
        return convertToCategoryDTO(updated);
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        categoryRepository.delete(category);
    }

    @Override
    public List<SubCategoryDTO> getSubCategories(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
        return subCategoryRepository.findByCategoryIdAndStatus(categoryId, Enums.ProductStatus.ACTIVE).stream()
                .map(this::convertToSubCategoryDTO)
                .collect(Collectors.toList());
    }

    @Override
    public SubCategoryDTO createSubCategory(Long categoryId, SubCategoryDTO subCategoryDTO) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
        
        SubCategory subCategory = new SubCategory();
        subCategory.setCategory(category);
        subCategory.setName(subCategoryDTO.getName());
        subCategory.setDescription(subCategoryDTO.getDescription());
        subCategory.setStatus(Enums.ProductStatus.ACTIVE);
        
        SubCategory saved = subCategoryRepository.save(subCategory);
        return convertToSubCategoryDTO(saved);
    }

    @Override
    public SubCategoryDTO updateSubCategory(Long subCategoryId, SubCategoryDTO subCategoryDTO) {
        SubCategory subCategory = subCategoryRepository.findById(subCategoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Subcategory not found with id: " + subCategoryId));
        
        subCategory.setName(subCategoryDTO.getName());
        subCategory.setDescription(subCategoryDTO.getDescription());
        if (subCategoryDTO.getStatus() != null) {
            subCategory.setStatus(Enums.ProductStatus.valueOf(subCategoryDTO.getStatus().toUpperCase()));
        }
        
        SubCategory updated = subCategoryRepository.save(subCategory);
        return convertToSubCategoryDTO(updated);
    }

    @Override
    public void deleteSubCategory(Long subCategoryId) {
        SubCategory subCategory = subCategoryRepository.findById(subCategoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Subcategory not found with id: " + subCategoryId));
        subCategoryRepository.delete(subCategory);
    }
}
