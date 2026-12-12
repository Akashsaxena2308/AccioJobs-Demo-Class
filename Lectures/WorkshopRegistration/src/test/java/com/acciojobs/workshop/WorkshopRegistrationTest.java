package com.acciojobs.workshop;

import com.acciojobs.workshop.repository.WorkshopRegistrationRepository;
import com.acciojobs.workshop.service.WorkshopRegistrationService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WorkshopRegistrationTest {
    @Autowired
    private WorkshopRegistrationService service;

    @Autowired
    private WorkshopRegistrationRepository registrations;

    @Test
    void createsRegistrationAndRejectsDuplicateFullAndMissing() {
        assertNotNull(service.register(1L, 101L).getId());
        assertEquals(409, registerStatus(1L, 101L));
        assertEquals(201, registerStatus(1L, 102L));
        assertEquals(409, registerStatus(1L, 103L));
        assertEquals(404, registerStatus(999L, 101L));
        assertEquals(2, registrations.countByWorkshopId(1L));
        assertEquals(0, service.availability(1L).spotsLeft());
    }

    @Test
    void twoPeopleCannotTakeTheLastPlace() throws Exception {
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService workers = Executors.newFixedThreadPool(2)) {
            Future<Integer> first = workers.submit(() -> compete(201L, ready, start));
            Future<Integer> second = workers.submit(() -> compete(202L, ready, start));
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            List<Integer> statuses = List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS));
            assertTrue(statuses.containsAll(List.of(201, 409)));
        }
        assertEquals(1, registrations.countByWorkshopId(2L));
    }

    @Autowired
    private MockMvc mvc;

    @Test
    void rejectsInvalidAttendeeAndReportsMissingWorkshop() throws Exception {
        mvc.perform(post("/practice/workshops/1/registrations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"attendeeId\":0}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/practice/workshops/999/availability"))
                .andExpect(status().isNotFound());
    }

    private int compete(long attendeeId, CountDownLatch ready, CountDownLatch start) throws InterruptedException {
        ready.countDown();
        if (!start.await(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Start signal timed out");
        }
        return registerStatus(2L, attendeeId);
    }

    private int registerStatus(long workshopId, long attendeeId) {
        try {
            service.register(workshopId, attendeeId);
            return 201;
        } catch (ResponseStatusException expected) {
            return expected.getStatusCode().value();
        }
    }
}
