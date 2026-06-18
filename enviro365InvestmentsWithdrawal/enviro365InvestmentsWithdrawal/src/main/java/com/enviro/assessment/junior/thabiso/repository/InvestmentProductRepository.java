package com.enviro.assessment.junior.thabiso.repository;

import com.enviro.assessment.junior.thabiso.model.InvestmentProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for InvestmentProduct entity.
 *
 * Includes a custom query method to fetch all products
 * belonging to a specific investor — used to build the
 * portfolio dashboard.
 */
@Repository
public interface InvestmentProductRepository extends JpaRepository<InvestmentProduct, Long> {

    /**
     * Finds all investment products belonging to a given investor.
     *
     * Spring Data JPA automatically generates the query
     * based on this method name:
     *   "findBy" + "InvestorId" → WHERE investor_id = ?
     */
    List<InvestmentProduct> findByInvestorId(Long investorId);
}