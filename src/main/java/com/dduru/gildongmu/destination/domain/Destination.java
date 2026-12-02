package com.dduru.gildongmu.destination.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "destinations")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Destination {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode;

    @Column(name = "country_name", nullable = false, length = 100)
    private String countryName;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(length = 500)
    private String image;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Builder
    public Destination(String countryCode, String countryName, String city, String image) {
        this.countryCode = countryCode;
        this.countryName = countryName;
        this.city = city;
        this.image = image;
        this.active = true;
    }

    public void update(String countryCode, String countryName, String city, String image) {
        this.countryCode = countryCode;
        this.countryName = countryName;
        this.city = city;
        this.image = image;
    }

    public void deactivate() {
        this.active = false;
    }
}
