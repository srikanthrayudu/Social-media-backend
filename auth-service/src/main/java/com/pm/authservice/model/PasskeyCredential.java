package com.pm.authservice.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "passkey")
public class PasskeyCredential {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "auth_user_id")
    private AuthUser authUser;

    @Column(name = "credential_id", nullable = false, unique = true)
    private String credentialIdBase64; // store as base64url

    @Column(name = "public_key", columnDefinition = "TEXT")
    private String publicKeyCoseBase64; // public key in COSE format base64url

    private long signCount;

    @Column(name = "status")
    private String status = "ACTIVE";

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "last_used_at")
    private Instant lastUsedAt;

    public PasskeyCredential() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public AuthUser getAuthUser() { return authUser; }
    public void setAuthUser(AuthUser authUser) { this.authUser = authUser; }

    public String getCredentialIdBase64() { return credentialIdBase64; }
    public void setCredentialIdBase64(String credentialIdBase64) { this.credentialIdBase64 = credentialIdBase64; }

    public String getPublicKeyCoseBase64() { return publicKeyCoseBase64; }
    public void setPublicKeyCoseBase64(String publicKeyCoseBase64) { this.publicKeyCoseBase64 = publicKeyCoseBase64; }

    public long getSignCount() { return signCount; }
    public void setSignCount(long signCount) { this.signCount = signCount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getLastUsedAt() { return lastUsedAt; }
    public void setLastUsedAt(Instant lastUsedAt) { this.lastUsedAt = lastUsedAt; }
}
