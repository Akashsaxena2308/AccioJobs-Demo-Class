package com.acciojobs.workshop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "practice_registration",
       uniqueConstraints = @UniqueConstraint(columnNames = {"workshop_id", "attendee_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkshopRegistration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workshop_id", nullable = false)
    private Workshop workshop;

    @Column(name = "attendee_id", nullable = false)
    private Long attendeeId;

    public WorkshopRegistration(Workshop workshop, Long attendeeId) {
        this.workshop = workshop;
        this.attendeeId = attendeeId;
    }
}
