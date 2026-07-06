package com.globb.backend.repository;

import java.util.List;
import java.util.Optional;

import com.globb.backend.entity.Portfolio;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {

    List<Portfolio> findByUserId(Long userId);

    Optional<Portfolio> findByUserIdAndProductName(Long userId, String productName);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Portfolio p where p.user.id = :userId and p.productName = :productName")
    Optional<Portfolio> findByUserIdAndProductNameForUpdate(
        @Param("userId") Long userId,
        @Param("productName") String productName
    );
}
