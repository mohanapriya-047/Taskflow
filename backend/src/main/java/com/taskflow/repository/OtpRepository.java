package com.taskflow.repository;

import com.taskflow.entity.OtpPurpose;
import com.taskflow.entity.OtpVerification;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface OtpRepository extends JpaRepository<OtpVerification, Long> {

    Optional<OtpVerification> findFirstByUserIdAndPurposeOrderByIdDesc(Long userId, OtpPurpose purpose);

    long countByUserIdAndPurposeAndCreatedAtAfter(Long userId, OtpPurpose purpose, Instant after);

    // Row locks stop parallel requests from getting past the attempt limit or reusing a token.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from OtpVerification o where o.id = :id")
    Optional<OtpVerification> lockById(@Param("id") Long id);

    @Query("select o.id from OtpVerification o where o.challengeHash = :hash")
    Optional<Long> findIdByChallengeHash(@Param("hash") String hash);

    @Query("select o.id from OtpVerification o where o.resetTokenHash = :hash")
    Optional<Long> findIdByResetTokenHash(@Param("hash") String hash);
}
