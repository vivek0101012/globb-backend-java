package com.globb.backend.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import com.globb.backend.dto.request.BuyStockRequest;
import com.globb.backend.dto.request.SellStockRequest;
import com.globb.backend.dto.response.PortfolioDataDto;
import com.globb.backend.dto.response.PortfolioHoldingDto;
import com.globb.backend.dto.response.PortfolioStatisticsDto;
import com.globb.backend.dto.response.TransactionDto;
import com.globb.backend.entity.Portfolio;
import com.globb.backend.entity.Transaction;
import com.globb.backend.entity.TransactionType;
import com.globb.backend.entity.User;
import com.globb.backend.exception.InsufficientBalanceException;
import com.globb.backend.exception.InsufficientSharesException;
import com.globb.backend.exception.UserNotFoundException;
import com.globb.backend.repository.PortfolioRepository;
import com.globb.backend.repository.TransactionRepository;
import com.globb.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PortfolioService {

    private final UserRepository userRepository;
    private final PortfolioRepository portfolioRepository;
    private final TransactionRepository transactionRepository;

    public PortfolioService(
        UserRepository userRepository,
        PortfolioRepository portfolioRepository,
        TransactionRepository transactionRepository
    ) {
        this.userRepository = userRepository;
        this.portfolioRepository = portfolioRepository;
        this.transactionRepository = transactionRepository;
    }

    /**
     * GET /api/data/portfoliodata/:userId equivalent. Groups every transaction
     * under the holding whose productName it matches, same as the original
     * controller's `.filter((t) => t.product_name === p.product_name)`.
     */
    @Transactional(readOnly = true)
    public PortfolioDataDto getPortfolioData(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(UserNotFoundException::new);

        List<Portfolio> holdings = portfolioRepository.findByUserId(userId);
        List<Transaction> transactions = transactionRepository.findByUserIdOrderByTimestampDesc(userId);

        List<PortfolioHoldingDto> portfolioDtos = holdings.stream()
            .map(holding -> toHoldingDto(holding, transactions))
            .toList();

        return new PortfolioDataDto(user.getBalance(), portfolioDtos);
    }

    private PortfolioHoldingDto toHoldingDto(Portfolio holding, List<Transaction> allTransactions) {
        List<TransactionDto> matching = allTransactions.stream()
            .filter(t -> t.getProductName().equals(holding.getProductName()))
            .sorted(Comparator.comparing(Transaction::getTimestamp).reversed())
            .map(t -> new TransactionDto(t.getType().toWireValue(), t.getQuantity(), t.getPrice(), t.getTimestamp()))
            .toList();

        PortfolioStatisticsDto stats = new PortfolioStatisticsDto(holding.getCurrentQuantity(), holding.getAveragePrice());
        return new PortfolioHoldingDto(holding.getProductName(), stats, matching);
    }

    /**
     * POST /api/portfolio/buy equivalent. Locks the user row and the (possibly
     * not-yet-existing) portfolio row for the duration of the transaction so two
     * concurrent buys can't both pass the balance check against the same stale
     * balance — same guarantee the Node version got from `SELECT ... FOR UPDATE`
     * inside a MySQL transaction.
     */
    @Transactional
    public void buyStock(BuyStockRequest request) {
        User user = userRepository.findByIdForUpdate(request.getUserId())
            .orElseThrow(UserNotFoundException::new);


        // fetch the stock price from backend here and verify dont trust the user

        BigDecimal cost = request.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

        if (user.getBalance().compareTo(cost) < 0) {
            throw new InsufficientBalanceException();
        }

        Portfolio holding = portfolioRepository
            .findByUserIdAndProductNameForUpdate(request.getUserId(), request.getProductName())
            .orElse(null);

        if (holding != null) {
            int oldQty = holding.getCurrentQuantity();
            BigDecimal oldAvg = holding.getAveragePrice();
            int newQty = oldQty + request.getQuantity();

            BigDecimal newAvg = oldAvg.multiply(BigDecimal.valueOf(oldQty))
                .add(request.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())))
                .divide(BigDecimal.valueOf(newQty), 4, java.math.RoundingMode.HALF_UP);

            holding.setCurrentQuantity(newQty);
            holding.setAveragePrice(newAvg);
            portfolioRepository.save(holding);
        } else {
            Portfolio newHolding = Portfolio.builder()
                .user(user)
                .productName(request.getProductName())
                .currentQuantity(request.getQuantity())
                .averagePrice(request.getPrice())
                .build();
            portfolioRepository.save(newHolding);
        }

        user.setBalance(user.getBalance().subtract(cost));
        userRepository.save(user);

        Transaction transaction = Transaction.builder()
            .user(user)
            .productName(request.getProductName())
            .type(TransactionType.BUY)
            .quantity(request.getQuantity())
            .price(request.getPrice())
            .build();
        transactionRepository.save(transaction);
    }

    /**
     * POST /api/portfolio/sell equivalent. Average cost basis of the remaining
     * shares is intentionally left untouched — only currentQuantity moves,
     * matching the original controller's comment and behavior exactly.
     */
    @Transactional
    public void sellStock(SellStockRequest request) {
        Portfolio holding = portfolioRepository
            .findByUserIdAndProductNameForUpdate(request.getUserId(), request.getProductName())
            .orElseThrow(InsufficientSharesException::new);

        if (holding.getCurrentQuantity() < request.getQuantity()) {
            throw new InsufficientSharesException();
        }


        // dont trust teh prices from user

        holding.setCurrentQuantity(holding.getCurrentQuantity() - request.getQuantity());
        portfolioRepository.save(holding);

        User user = userRepository.findByIdForUpdate(request.getUserId())
            .orElseThrow(UserNotFoundException::new);

        BigDecimal proceeds = request.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));
        user.setBalance(user.getBalance().add(proceeds));
        userRepository.save(user);

        Transaction transaction = Transaction.builder()
            .user(user)
            .productName(request.getProductName())
            .type(TransactionType.SELL)
            .quantity(request.getQuantity())
            .price(request.getPrice())
            .build();
        transactionRepository.save(transaction);
    }
}
