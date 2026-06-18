package com.enviro.assessment.junior.thabiso.repository;

import com.enviro.assessment.junior.thabiso.model.Investor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for Investor entity.
 *
 * Extending JpaRepository gives us these methods for free:
 *   - save(investor)
 *   - findById(id)
 *   - findAll()
 *   - deleteById(id)
 *   - existsById(id)
 *
 * Spring Data JPA generates the implementation at runtime —
 * we only need to declare the interface.
 */
@Repository
public interface InvestorRepository extends JpaRepository<Investor, Long> {

}