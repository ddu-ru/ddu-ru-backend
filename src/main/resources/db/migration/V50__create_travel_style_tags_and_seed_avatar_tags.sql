CREATE TABLE travel_style_tags (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin NOT NULL,
    created_at DATETIME(6) NOT NULL,
    modified_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_travel_style_tags_name UNIQUE (name)
);

INSERT INTO travel_style_tags (name, created_at, modified_at)
SELECT DISTINCT normalized.name, NOW(6), NOW(6)
FROM (
    SELECT REGEXP_REPLACE(t.tag_name, '^[[:space:]]+|[[:space:]]+$', '') COLLATE utf8mb4_0900_bin AS name
    FROM avatar_profiles a
    CROSS JOIN JSON_TABLE(a.tags, '$[*]' COLUMNS (
        tag_name TEXT CHARACTER SET utf8mb4 PATH '$' ERROR ON ERROR
    )) AS t
) AS normalized
WHERE normalized.name <> '';
