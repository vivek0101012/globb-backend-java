package com.globb.backend.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BuyStockRequest {

    @NotNull(message = "Invalid buy request.")
    private Long userId;

    @NotBlank(message = "Invalid buy request.")
    private String productName;

    @NotNull(message = "Invalid buy request.")
    @DecimalMin(value = "0.0001", message = "Invalid buy request.")
    private BigDecimal price;

    @NotNull(message = "Invalid buy request.")
    @Min(value = 1, message = "Invalid buy request.")
    private Integer quantity;
}
