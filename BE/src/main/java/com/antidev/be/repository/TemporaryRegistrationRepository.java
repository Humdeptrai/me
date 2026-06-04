package com.antidev.be.repository;

import com.antidev.be.entity.TemporaryRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TemporaryRegistrationRepository extends JpaRepository<TemporaryRegistration, Long> {
    Optional<TemporaryRegistration> findByEmail(String email);

    @Modifying
    @Query("DELETE FROM TemporaryRegistration t WHERE t.email = :email")
    void deleteByEmail(@Param("email") String email);
}
