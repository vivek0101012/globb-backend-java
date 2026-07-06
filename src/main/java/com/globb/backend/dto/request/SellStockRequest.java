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
public class SellStockRequest {

    @NotNull(message = "Invalid sell request.")
    private Long userId;

    @NotBlank(message = "Invalid sell request.")
    private String productName;

    @NotNull(message = "Invalid sell request.")
    @DecimalMin(value = "0.0001", message = "Invalid sell request.")
    private BigDecimal price;

    @NotNull(message = "Invalid sell request.")
    @Min(value = 1, message = "Invalid sell request.")
    private Integer quantity;
}
