CREATE TABLE official_theme_events (
    id BIGINT NOT NULL AUTO_INCREMENT,
    destination_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(5000) NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    meeting_location VARCHAR(255) NOT NULL,
    capacity INT NOT NULL,
    confirmed_count INT NOT NULL DEFAULT 0,
    application_opens_at DATETIME(6) NOT NULL,
    application_closes_at DATETIME(6) NOT NULL,
    event_starts_at DATETIME(6) NOT NULL,
    event_ends_at DATETIME(6) NOT NULL,
    publication_status VARCHAR(16) NOT NULL,
    created_at DATETIME(6) DEFAULT NULL,
    modified_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_official_theme_destination FOREIGN KEY (destination_id) REFERENCES destinations (id),
    CONSTRAINT chk_official_theme_capacity CHECK (capacity > 0 AND confirmed_count BETWEEN 0 AND capacity),
    CONSTRAINT chk_official_theme_schedule CHECK (
        application_opens_at < application_closes_at
        AND application_closes_at < event_starts_at
        AND event_starts_at < event_ends_at
    ),
    CONSTRAINT chk_official_theme_publication CHECK (publication_status IN ('DRAFT', 'PUBLISHED')),
    INDEX idx_official_theme_public_list (publication_status, application_opens_at, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE official_theme_tickets (
    id BIGINT NOT NULL AUTO_INCREMENT,
    event_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    status VARCHAR(16) NOT NULL,
    claim_version BIGINT NOT NULL,
    issued_at DATETIME(6) NOT NULL,
    cancelled_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_official_theme_ticket_event FOREIGN KEY (event_id) REFERENCES official_theme_events (id),
    CONSTRAINT fk_official_theme_ticket_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT uk_official_theme_ticket_event_user UNIQUE (event_id, user_id),
    CONSTRAINT chk_official_theme_ticket_state CHECK (
        claim_version >= 1
        AND ((status = 'CONFIRMED' AND cancelled_at IS NULL)
              OR (status = 'CANCELLED' AND cancelled_at IS NOT NULL))
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
