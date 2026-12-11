package com.acciojobs.workshop.controller;

import com.acciojobs.workshop.entity.WorkshopRegistration;
import com.acciojobs.workshop.service.WorkshopRegistrationService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/practice/workshops")
@RequiredArgsConstructor
public class WorkshopRegistrationApi {
    private final WorkshopRegistrationService service;

    public record SignUp(@NotNull @Positive Long attendeeId) {
    }

    public record SignUpResult(Long registrationId, Long workshopId, Long attendeeId) {
    }

    @GetMapping("/{workshopId}/availability")
    public WorkshopRegistrationService.Availability availability(@PathVariable Long workshopId) {
        return service.availability(workshopId);
    }

    @PostMapping("/{workshopId}/registrations")
    @ResponseStatus(HttpStatus.CREATED)
    public SignUpResult register(@PathVariable Long workshopId, @Valid @RequestBody SignUp input) {
        WorkshopRegistration registration = service.register(workshopId, input.attendeeId());
        return new SignUpResult(registration.getId(), workshopId, input.attendeeId());
    }
}
