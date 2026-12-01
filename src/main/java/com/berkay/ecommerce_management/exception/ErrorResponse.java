package com.berkay.ecommerce_management.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL) // Null olan alanları JSON'da gizler
public record ErrorResponse(LocalDateTime timestamp,
                            int status,
                            String error,
                            String message,
                            Map<String, String> validationErrors
) {


}

