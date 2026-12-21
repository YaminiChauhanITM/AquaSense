package com.example.backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "refresh_tokens", indexes = @Index(name = "idx_refresh_token_hash", columnList = "token_hash", unique = true))
public class RefreshToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional=false)
    @JoinColumn(name="user_id", nullable=false)
    private User user;
    @Column(name="token_hash", nullable=false, unique=true, length=64)
    private String tokenHash;
    @Column(name="expires_at", nullable=false)
    private Instant expiresAt;
    @Column(nullable=false)
    private boolean revoked;
    @Column(name="replaced_by_hash", length=64)
    private String replacedByHash;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public User getUser(){return user;} public void setUser(User user){this.user=user;}
    public String getTokenHash(){return tokenHash;} public void setTokenHash(String tokenHash){this.tokenHash=tokenHash;}
    public Instant getExpiresAt(){return expiresAt;} public void setExpiresAt(Instant expiresAt){this.expiresAt=expiresAt;}
    public boolean isRevoked(){return revoked;} public void setRevoked(boolean revoked){this.revoked=revoked;}
    public String getReplacedByHash(){return replacedByHash;} public void setReplacedByHash(String replacedByHash){this.replacedByHash=replacedByHash;}
}
