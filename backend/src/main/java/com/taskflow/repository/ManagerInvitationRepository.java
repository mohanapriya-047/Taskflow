package com.taskflow.repository;

import com.taskflow.entity.ManagerInvitation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface ManagerInvitationRepository extends JpaRepository<ManagerInvitation, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ManagerInvitation> findByCodeHash(String codeHash);
}
