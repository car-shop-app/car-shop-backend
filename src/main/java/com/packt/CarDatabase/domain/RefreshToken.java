//package com.packt.CarDatabase.domain;
//
//import jakarta.persistence.*;
//
//import java.time.Instant;
//
//@Entity
//@Table(name = "refresh_tokens")
//public class RefreshToken {
//
//    public RefreshToken() {
//    }
//
//    public RefreshToken(
//            String token,
//            String username,
//            String deviceId,
//            Instant expiryDate,
//            boolean revoked,
//            Instant createdAt) {
//
//        this.token = token;
//        this.username = username;
//        this.deviceId = deviceId;
//        this.expiryDate = expiryDate;
//        this.revoked = revoked;
//        this.createdAt = createdAt;
//    }
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    private String token;
//
//    private String username;
//
//    private String deviceId;
//
//    private Instant expiryDate;
//
//    private boolean revoked;
//
//    private Instant createdAt;
//
//    public Long getId() {
//        return id;
//    }
//
//    public void setId(Long id) {
//        this.id = id;
//    }
//
//    public String getToken() {
//        return token;
//    }
//
//    public void setToken(String token) {
//        this.token = token;
//    }
//
//    public String getUsername() {
//        return username;
//    }
//
//    public void setUsername(String username) {
//        this.username = username;
//    }
//
//    public String getDeviceId() {
//        return deviceId;
//    }
//
//    public void setDeviceId(String deviceId) {
//        this.deviceId = deviceId;
//    }
//
//    public Instant getExpiryDate() {
//        return expiryDate;
//    }
//
//    public void setExpiryDate(Instant expiryDate) {
//        this.expiryDate = expiryDate;
//    }
//
//    public boolean isRevoked() {
//        return revoked;
//    }
//
//    public void setRevoked(boolean revoked) {
//        this.revoked = revoked;
//    }
//
//    public Instant getCreatedAt() {
//        return createdAt;
//    }
//
//    public void setCreatedAt(Instant createdAt) {
//        this.createdAt = createdAt;
//    }
//}

package com.packt.CarDatabase.domain;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * SHA-256 hex of the raw token. The raw value only ever exists in the cookie.
     */
    private String token;

    private String username;

    private String deviceId;

    private Instant expiryDate;

    private boolean revoked;

    private Instant createdAt;

    /**
     * When the login that started this chain of rotated tokens happened (absolute session cap).
     */
    private Instant sessionStartedAt;

    /**
     * Set when this token was revoked because it was rotated (null if revoked by logout).
     */
    private Instant rotatedAt;

    public RefreshToken() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public Instant getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Instant expiryDate) {
        this.expiryDate = expiryDate;
    }

    public boolean isRevoked() {
        return revoked;
    }

    public void setRevoked(boolean revoked) {
        this.revoked = revoked;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getSessionStartedAt() {
        return sessionStartedAt;
    }

    public void setSessionStartedAt(Instant sessionStartedAt) {
        this.sessionStartedAt = sessionStartedAt;
    }

    public Instant getRotatedAt() {
        return rotatedAt;
    }

    public void setRotatedAt(Instant rotatedAt) {
        this.rotatedAt = rotatedAt;
    }
}