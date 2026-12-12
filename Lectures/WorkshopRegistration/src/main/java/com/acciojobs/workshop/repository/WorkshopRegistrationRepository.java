package com.acciojobs.workshop.repository;

import com.acciojobs.workshop.entity.WorkshopRegistration;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkshopRegistrationRepository extends JpaRepository<WorkshopRegistration, Long> {
    boolean existsByWorkshopIdAndAttendeeId(Long workshopId, Long attendeeId);

    long countByWorkshopId(Long workshopId);
}
