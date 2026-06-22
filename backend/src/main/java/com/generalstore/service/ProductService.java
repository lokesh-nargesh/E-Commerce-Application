package com.generalstore.service;

import com.generalstore.dto.ProductDTO;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {
    Page<ProductDTO> getFilteredProducts(String search, Long categoryId, Long subcategoryId,
                                         BigDecimal minPrice, BigDecimal maxPrice, String sortBy,
                                         int page, int size);
    ProductDTO getProductById(Long id);
    ProductDTO createProduct(ProductDTO productDTO);
    ProductDTO updateProduct(Long id, ProductDTO productDTO);
    void deleteProduct(Long id);
    ProductDTO addProductImages(Long id, List<String> imageUrls);
    List<ProductDTO> getLowStockProducts(Integer threshold);
}
