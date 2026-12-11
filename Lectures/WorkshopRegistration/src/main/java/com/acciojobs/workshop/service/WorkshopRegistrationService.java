package com.acciojobs.workshop.service;

import com.acciojobs.workshop.entity.Workshop;
import com.acciojobs.workshop.entity.WorkshopRegistration;
import com.acciojobs.workshop.repository.WorkshopRepository;
import com.acciojobs.workshop.repository.WorkshopRegistrationRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class WorkshopRegistrationService {
    private final WorkshopRepository workshops;
    private final WorkshopRegistrationRepository registrations;

    public record Availability(Long workshopId, String title, int capacity, long registered, long spotsLeft) {
    }

    @Transactional(readOnly = true)
    public Availability availability(Long workshopId) {
        //Validate workshop
        Workshop workshop = workshops.findById(workshopId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Workshop not found"));
        //GET COUNT
        long registered = registrations.countByWorkshopId(workshopId);
        return new Availability(workshop.getId(), workshop.getTitle(), workshop.getCapacity(),
                registered, workshop.getCapacity() - registered);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WorkshopRegistration register(Long workshopId, Long attendeeId) {
        //Validate workshop
        Workshop workshop = workshops.findForUpdateById(workshopId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Workshop not found"));


        if (registrations.existsByWorkshopIdAndAttendeeId(workshopId, attendeeId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Attendee already registered");
        }
        if (registrations.countByWorkshopId(workshopId) >= workshop.getCapacity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Workshop is full");
        }

        return registrations.save(new WorkshopRegistration(workshop, attendeeId));
    }
}
