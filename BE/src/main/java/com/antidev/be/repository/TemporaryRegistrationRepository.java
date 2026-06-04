package com.antidev.be.repository;

import com.antidev.be.entity.TemporaryRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TemporaryRegistrationRepository extends JpaRepository<TemporaryRegistration, Long> {
    Optional<TemporaryRegistration> findByEmail(String email);

    void deleteByEmail(String email);
}
