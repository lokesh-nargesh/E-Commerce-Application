package com.generalstore.serviceImpl;

import com.generalstore.dto.ProductDTO;
import com.generalstore.entity.*;
import com.generalstore.exception.ResourceNotFoundException;
import com.generalstore.repository.CategoryRepository;
import com.generalstore.repository.ProductImageRepository;
import com.generalstore.repository.ProductRepository;
import com.generalstore.repository.SubCategoryRepository;
import com.generalstore.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SubCategoryRepository subCategoryRepository;

    @Autowired
    private ProductImageRepository productImageRepository;

    private ProductDTO convertToProductDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setCategoryId(product.getCategory().getId());
        dto.setCategoryName(product.getCategory().getName());
        dto.setSubcategoryId(product.getSubCategory().getId());
        dto.setSubcategoryName(product.getSubCategory().getName());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setBrand(product.getBrand());
        dto.setPrice(product.getPrice());
        dto.setDiscountPrice(product.getDiscountPrice());
        dto.setStockQuantity(product.getStockQuantity());
        dto.setUnit(product.getUnit());
        dto.setWeight(product.getWeight());
        dto.setRating(product.getRating());
        dto.setReviewCount(product.getReviewCount());
        dto.setStatus(product.getStatus().name());
        if (product.getImages() != null) {
            dto.setImageUrls(product.getImages().stream()
                    .map(ProductImage::getImageUrl)
                    .collect(Collectors.toList()));
        }
        return dto;
    }

    @Override
    public Page<ProductDTO> getFilteredProducts(String search, Long categoryId, Long subcategoryId,
                                                 BigDecimal minPrice, BigDecimal maxPrice, String sortBy,
                                                 int page, int size) {
        Sort sort = Sort.by("name").ascending(); // Default sort
        if (sortBy != null) {
            switch (sortBy.toLowerCase()) {
                case "priceasc":
                    sort = Sort.by("price").ascending();
                    break;
                case "pricedesc":
                    sort = Sort.by("price").descending();
                    break;
                case "rating":
                    sort = Sort.by("rating").descending();
                    break;
                case "newest":
                    sort = Sort.by("createdDate").descending();
                    break;
            }
        }

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> productPage = productRepository.filterProducts(
                search, categoryId, subcategoryId, minPrice, maxPrice, Enums.ProductStatus.ACTIVE, pageable);

        return productPage.map(this::convertToProductDTO);
    }

    @Override
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return convertToProductDTO(product);
    }

    @Override
    public ProductDTO createProduct(ProductDTO productDTO) {
        Category category = categoryRepository.findById(productDTO.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + productDTO.getCategoryId()));
        SubCategory subCategory = subCategoryRepository.findById(productDTO.getSubcategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Subcategory not found with id: " + productDTO.getSubcategoryId()));

        Product product = new Product();
        product.setCategory(category);
        product.setSubCategory(subCategory);
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setBrand(productDTO.getBrand());
        product.setPrice(productDTO.getPrice());
        product.setDiscountPrice(productDTO.getDiscountPrice());
        product.setStockQuantity(productDTO.getStockQuantity());
        product.setUnit(productDTO.getUnit());
        product.setWeight(productDTO.getWeight());
        product.setStatus(Enums.ProductStatus.ACTIVE);

        Product saved = productRepository.save(product);
        return convertToProductDTO(saved);
    }

    @Override
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        Category category = categoryRepository.findById(productDTO.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + productDTO.getCategoryId()));
        SubCategory subCategory = subCategoryRepository.findById(productDTO.getSubcategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Subcategory not found with id: " + productDTO.getSubcategoryId()));

        product.setCategory(category);
        product.setSubCategory(subCategory);
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setBrand(productDTO.getBrand());
        product.setPrice(productDTO.getPrice());
        product.setDiscountPrice(productDTO.getDiscountPrice());
        product.setStockQuantity(productDTO.getStockQuantity());
        product.setUnit(productDTO.getUnit());
        product.setWeight(productDTO.getWeight());
        if (productDTO.getStatus() != null) {
            product.setStatus(Enums.ProductStatus.valueOf(productDTO.getStatus().toUpperCase()));
        }

        Product updated = productRepository.save(product);
        return convertToProductDTO(updated);
    }

    @Override
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        productRepository.delete(product);
    }

    @Override
    public ProductDTO addProductImages(Long id, List<String> imageUrls) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        // Clear existing images first
        product.getImages().clear();

        for (String url : imageUrls) {
            ProductImage img = new ProductImage();
            img.setProduct(product);
            img.setImageUrl(url);
            product.getImages().add(img);
        }

        Product updated = productRepository.save(product);
        return convertToProductDTO(updated);
    }

    @Override
    public List<ProductDTO> getLowStockProducts(Integer threshold) {
        return productRepository.findByStockQuantityLessThanAndStatus(threshold, Enums.ProductStatus.ACTIVE).stream()
                .map(this::convertToProductDTO)
                .collect(Collectors.toList());
    }
}
