package com.enviro.assessment.junior.thabiso.repository;

import com.enviro.assessment.junior.thabiso.model.WithdrawalNotice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for WithdrawalNotice entity.
 *
 * Includes custom query methods used to:
 *   - Display withdrawal history for a specific product
 *   - Filter withdrawals for CSV export (by date range)
 */
@Repository
public interface WithdrawalNoticeRepository extends JpaRepository<WithdrawalNotice, Long> {

    /**
     * Finds all withdrawal notices for a specific product,
     * ordered by most recent first.
     * Used to populate the withdrawal history table.
     */
    List<WithdrawalNotice> findByProductIdOrderByCreatedAtDesc(Long productId);

    /**
     * Finds all withdrawal notices within a date range.
     * Used for CSV export filtering.
     */
    List<WithdrawalNotice> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Finds all withdrawal notices for a specific product
     * within a date range — used for filtered CSV export
     * per investor/product.
     */
    List<WithdrawalNotice> findByProductIdAndCreatedAtBetween(
            Long productId, LocalDateTime startDate, LocalDateTime endDate
    );
}