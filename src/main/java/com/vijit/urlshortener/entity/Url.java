package com.vijit.urlshortener.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "urls")
public class Url {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "original_url", nullable = false, length = 2048)
    private String originalUrl;

    protected Url() {
    }

    public Url(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public Long getId() { return id; }
    public String getOriginalUrl() { return originalUrl; }
}
