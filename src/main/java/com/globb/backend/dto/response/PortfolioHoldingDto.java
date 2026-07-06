package com.globb.backend.dto.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioHoldingDto {

    private String productName;
    private PortfolioStatisticsDto statistics;
    private List<TransactionDto> transactions;
}
