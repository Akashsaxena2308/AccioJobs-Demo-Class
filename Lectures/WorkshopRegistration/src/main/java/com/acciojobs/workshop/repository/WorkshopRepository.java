package com.acciojobs.workshop.repository;

import com.acciojobs.workshop.entity.Workshop;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Workshop> findForUpdateById(Long id);
}
