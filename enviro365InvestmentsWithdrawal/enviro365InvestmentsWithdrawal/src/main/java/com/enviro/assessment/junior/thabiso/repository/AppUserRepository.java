package com.enviro.assessment.junior.thabiso.repository;

import com.enviro.assessment.junior.thabiso.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmail(String email);
}