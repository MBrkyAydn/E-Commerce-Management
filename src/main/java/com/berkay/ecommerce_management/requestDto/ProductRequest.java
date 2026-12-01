package com.berkay.ecommerce_management.requestDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRequest( @NotBlank(message = "Product name is required")
                              @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
                              String name,

                              @Size(max = 500, message = "Description cannot exceed 500 characters")
                              String description,


                              @NotNull(message = "Price is required")
                              @Positive(message = "Price must be greater than zero")
                              BigDecimal price,


                              @NotBlank(message = "SKU is required")
                              @Size(min = 3, max = 50, message = "SKU must be between 3 and 50 characters")
                              String sku,


                              @NotNull(message = "Category ID is required")
                              Long categoryId) {



}
