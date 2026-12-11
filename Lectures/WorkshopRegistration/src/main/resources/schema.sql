CREATE TABLE IF NOT EXISTS practice_workshop (
    id BIGINT PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    capacity INT NOT NULL CHECK (capacity > 0)
);

CREATE TABLE IF NOT EXISTS practice_registration (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    workshop_id BIGINT NOT NULL,
    attendee_id BIGINT NOT NULL,
    CONSTRAINT fk_practice_registration_workshop
        FOREIGN KEY (workshop_id) REFERENCES practice_workshop(id),
    CONSTRAINT uq_practice_workshop_attendee UNIQUE (workshop_id, attendee_id)
);
