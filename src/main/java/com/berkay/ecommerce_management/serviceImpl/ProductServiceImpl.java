package com.berkay.ecommerce_management.serviceImpl;


import com.berkay.ecommerce_management.entity.Category;
import com.berkay.ecommerce_management.entity.Product;
import com.berkay.ecommerce_management.exception.DuplicateResourceException;
import com.berkay.ecommerce_management.exception.ResourceNotFoundException;
import com.berkay.ecommerce_management.mapper.ProductMapper;
import com.berkay.ecommerce_management.repository.CategoryRepository;
import com.berkay.ecommerce_management.repository.ProductRepository;
import com.berkay.ecommerce_management.requestDto.ProductRequest;
import com.berkay.ecommerce_management.responseDto.ProductResponse;
import com.berkay.ecommerce_management.service.ProductService;
import com.berkay.ecommerce_management.specification.ProductSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        String normalizedSku = request.sku().trim().toUpperCase();
        String normalizedName = request.name().trim();

        if (productRepository.existsBySku(normalizedSku)) {
            throw new DuplicateResourceException("Product with SKU '" + normalizedSku + "' already exists");
        }
        if (productRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new DuplicateResourceException("Product with name '" + normalizedName + "' already exists");
        }

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category with id '" + request.categoryId() + "' not found"));
        Product product = productMapper.toEntity(request, category);
        Product savedProduct = productRepository.save(product);
        return productMapper.toResponse(savedProduct);


    }
    @Override
    public Page<ProductResponse> getAllProducts(
            String name,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable) {

        Specification<Product> spec = ProductSpecification.isActive()
                .and(ProductSpecification.hasName(name))
                .and(ProductSpecification.hasCategoryId(categoryId))
                .and(ProductSpecification.hasMinPrice(minPrice))
                .and(ProductSpecification.hasMaxPrice(maxPrice));

        return productRepository.findAll(spec, pageable)
                .map(productMapper::toResponse);
    }
    @Override
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .filter(Product::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return productMapper.toResponse(product);
    }
    @Override
    public List<ProductResponse> getProductsByCategory(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category not found with id: " + categoryId);
        }
        return productRepository.findByCategoryIdAndActiveTrue(categoryId)
                .stream()
                .map(productMapper::toResponse)
                .toList();
    }
    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .filter(Product::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        String normalizedSku = request.sku().trim().toUpperCase();
        String normalizedName = request.name().trim();
        if (!product.getSku().equalsIgnoreCase(normalizedSku) && productRepository.existsBySku(normalizedSku)) {
            throw new DuplicateResourceException("Product with SKU '" + normalizedSku + "' already exists");
        }
        if (!product.getName().equalsIgnoreCase(normalizedName) && productRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new DuplicateResourceException("Product with name '" + normalizedName + "' already exists");
        }
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.categoryId()));
        product.setName(normalizedName);
        product.setDescription(request.description() != null ? request.description().trim() : null);
        product.setPrice(request.price());
        product.setSku(normalizedSku);
        product.setCategory(category);
        Product updatedProduct = productRepository.save(product);
        return productMapper.toResponse(updatedProduct);
    }
    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .filter(Product::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        product.setActive(false); // Soft Delete
        productRepository.save(product);
    }
}
