package com.travely.auth.mfa.repository;

import com.travely.auth.mfa.entities.MfaChallenge;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MfaChallengeRepository extends JpaRepository<MfaChallenge, Long> {

    @EntityGraph(attributePaths = "user")
    Optional<MfaChallenge> findByTokenHash(String tokenHash);
}
