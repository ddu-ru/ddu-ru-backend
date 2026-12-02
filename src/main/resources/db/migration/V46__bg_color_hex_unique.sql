ALTER TABLE bg_colors
    ADD CONSTRAINT uk_bg_colors_hex_code UNIQUE (hex_code);
