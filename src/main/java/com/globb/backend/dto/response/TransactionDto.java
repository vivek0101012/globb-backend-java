package com.globb.backend.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDto {

    /** Lower-case "buy"/"sell", matching the original API's JSON. */
    private String type;
    private Integer quantity;
    private BigDecimal price;
    private LocalDateTime timestamp;
}
