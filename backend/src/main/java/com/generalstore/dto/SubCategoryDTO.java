package com.generalstore.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SubCategoryDTO {
    private Long id;
    
    private Long categoryId;
    
    @NotBlank(message = "Subcategory name is required")
    private String name;
    
    private String description;
    private String status;
}
