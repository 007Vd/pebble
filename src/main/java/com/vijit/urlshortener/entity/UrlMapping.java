package com.vijit.urlshortener.entity;

import com.vijit.urlshortener.enumtype.UrlStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Transient;
import org.springframework.data.domain.Persistable;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "url_mappings")
public class UrlMapping implements Persistable<Long> {

    @Id
    private Long id;

    @Transient
    private boolean newEntity = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "url_id", nullable = false)
    private Url url;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "short_code", nullable = false, unique = true, length = 16)
    private String shortCode;

    @Column(name = "creation_time", nullable = false, updatable = false)
    private Instant creationTime;

    @Column(name = "expiry_time")
    private Instant expiryTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UrlStatus status;

    protected UrlMapping() {
    }

    public UrlMapping(Long id, Url url, User user, String shortCode, Instant expiryTime) {
        this.id = id;
        this.url = url;
        this.user = user;
        this.shortCode = shortCode;
        this.expiryTime = expiryTime;
        this.status = UrlStatus.ACTIVE;
    }

    @PrePersist
    void onCreate() {
        if (creationTime == null) {
            creationTime = Instant.now();
        }
        if (status == null) {
            status = UrlStatus.ACTIVE;
        }
    }

    public boolean isExpiredAt(Instant instant) {
        return expiryTime != null && !expiryTime.isAfter(instant);
    }

    public void markExpired() {
        this.status = UrlStatus.EXPIRED;
    }

    public void disable() {
        this.status = UrlStatus.DISABLED;
    }

    public boolean isActive() {
        return status == UrlStatus.ACTIVE;
    }

    @Override
    public Long getId() { return id; }

    @Override
    @Transient
    public boolean isNew() { return newEntity; }

    @PostPersist
    @PostLoad
    void markNotNew() {
        this.newEntity = false;
    }
    public Url getUrl() { return url; }
    public User getUser() { return user; }
    public String getShortCode() { return shortCode; }
    public Instant getCreationTime() { return creationTime; }
    public Instant getExpiryTime() { return expiryTime; }
    public UrlStatus getStatus() { return status; }
}
