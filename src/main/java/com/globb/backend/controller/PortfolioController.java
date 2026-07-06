package com.globb.backend.controller;

import com.globb.backend.dto.request.BuyStockRequest;
import com.globb.backend.dto.request.SellStockRequest;
import com.globb.backend.dto.response.ApiResult;
import com.globb.backend.dto.response.PortfolioDataDto;
import com.globb.backend.service.PortfolioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PortfolioController {

    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @GetMapping("/data/portfoliodata/{userId}")
    public ResponseEntity<ApiResult<PortfolioDataDto>> getPortfolioData(@PathVariable Long userId) {
        PortfolioDataDto data = portfolioService.getPortfolioData(userId);
        return ResponseEntity.ok(ApiResult.ok(data));
    }

    @PostMapping("/portfolio/buy")
    public ResponseEntity<ApiResult<Void>> buy(@Valid @RequestBody BuyStockRequest request) {
        portfolioService.buyStock(request);
        return ResponseEntity.ok(ApiResult.<Void>ok("Stock purchased successfully."));
    }

    @PostMapping("/portfolio/sell")
    public ResponseEntity<ApiResult<Void>> sell(@Valid @RequestBody SellStockRequest request) {
        portfolioService.sellStock(request);
        return ResponseEntity.ok(ApiResult.<Void>ok("Stock sold successfully."));
    }
}
