CREATE TABLE user_hidden_travel_style_tags (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    travel_style_tag_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    modified_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_hidden_travel_style_user_tag UNIQUE (user_id, travel_style_tag_id),
    CONSTRAINT fk_hidden_travel_style_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_hidden_travel_style_tag FOREIGN KEY (travel_style_tag_id) REFERENCES travel_style_tags(id)
);
