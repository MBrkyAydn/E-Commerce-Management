package com.berkay.ecommerce_management.mapper;

import com.berkay.ecommerce_management.entity.Category;
import com.berkay.ecommerce_management.entity.Product;
import com.berkay.ecommerce_management.requestDto.ProductRequest;
import com.berkay.ecommerce_management.responseDto.ProductResponse;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {
    public Product toEntity(ProductRequest request, Category category) {
        Product product = new Product();
        product.setName(request.name().trim());
        product.setDescription(request.description() != null ? request.description().trim() : null);
        product.setPrice(request.price());
        product.setSku(request.sku().trim().toUpperCase());
        product.setCategory(category);
        product.setActive(true);
        return product;


    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getSku(),
                product.isActive(),
                product.getCategory().getId(),
                product.getCategory().getName()
        );


    }
}

