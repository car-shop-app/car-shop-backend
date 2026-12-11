//package com.packt.CarDatabase.service;
//
//import org.springframework.stereotype.Service;
//
//import com.packt.CarDatabase.domain.RefreshToken;
//import com.packt.CarDatabase.repository.RefreshTokenRepository;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.security.SecureRandom;
//import java.time.Instant;
//import java.util.Base64;
//import java.util.List;
//import java.util.Optional;
//
//@Service
//public class RefreshTokenService {
//
//    private static final long REFRESH_TOKEN_EXPIRATION_SECONDS = 7 * 24 * 60 * 60;
//    private final RefreshTokenRepository repository;
//
//    public RefreshTokenService(RefreshTokenRepository repository) {
//        this.repository = repository;
//    }
//
//    /**
//     * Create refresh token
//     */
//    public RefreshToken createRefreshToken(String username, String deviceId) {
//        RefreshToken refreshToken = new RefreshToken();
//        refreshToken.setToken(generateSecureToken());
//        refreshToken.setUsername(username);
//        refreshToken.setDeviceId(deviceId);
//        refreshToken.setCreatedAt(Instant.now());
//        refreshToken.setExpiryDate(Instant.now().plusSeconds(REFRESH_TOKEN_EXPIRATION_SECONDS));
//        refreshToken.setRevoked(false);
//
//        return repository.save(refreshToken);
//    }
//
//    /**
//     * Validate refresh token
//     */
//    public boolean validateRefreshToken(String token) {
//        Optional<RefreshToken> optional = repository.findByToken(token);
//
//        if (optional.isEmpty()) {
//            return false;
//        }
//
//        RefreshToken refreshToken = optional.get();
//        if (refreshToken.isRevoked()) {
//            return false;
//        }
//        return refreshToken.getExpiryDate().isAfter(Instant.now());
//    }
//
//    /**
//     * Find refresh token
//     */
//    public Optional<RefreshToken> findByToken(String token) {
//        return repository.findByToken(token);
//    }
//
//    /**
//     * Revoke one refresh token
//     */
//    @Transactional
//    public void revokeRefreshToken(String token) {
//        repository.findByToken(token).ifPresent(refreshToken -> {
//            refreshToken.setRevoked(true);
//            repository.save(refreshToken);
//        });
//    }
//
//    /**
//     * Revoke all sessions for a user
//     */
//    @Transactional
//    public void revokeAllUserTokens(String username) {
//        List<RefreshToken> tokens = repository.findByUsername(username);
//        for (RefreshToken token : tokens) {
//            token.setRevoked(true);
//            repository.save(token);
//        }
//    }
//
//    /**
//     * Rotate refresh token
//     */
//    @Transactional
//    public RefreshToken rotateRefreshToken(String oldToken) {
//        RefreshToken current = repository.findByToken(oldToken).orElseThrow(
//                () -> new RuntimeException("Refresh token not found"));
//        current.setRevoked(true);
//        repository.save(current);
//        return createRefreshToken(current.getUsername(), current.getDeviceId());
//    }
//
//    /**
//     * Generate secure token
//     */
//    private String generateSecureToken() {
//        byte[] randomBytes = new byte[64];
//        new SecureRandom().nextBytes(randomBytes);
//
//        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
//    }
//}


package com.packt.CarDatabase.service;

import com.packt.CarDatabase.domain.RefreshToken;
import com.packt.CarDatabase.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

@Service
public class RefreshTokenService {

    /**
     * Result of a successful rotation: who it is for and the new RAW token (for the cookie).
     */
    public record Rotation(String username, String rawToken) {
    }

    private static final SecureRandom RANDOM = new SecureRandom();

    private final RefreshTokenRepository repository;
    private final Duration idleTimeout;
    private final Duration maxSession;
    private final Duration reuseGrace;

    public RefreshTokenService(
            RefreshTokenRepository repository,
            @Value("${app.auth.refresh-idle-minutes:30}") long idleMinutes,
            @Value("${app.auth.session-max-hours:8}") long maxSessionHours,
            @Value("${app.auth.refresh-grace-seconds:10}") long graceSeconds) {

        this.repository = repository;
        this.idleTimeout = Duration.ofMinutes(idleMinutes);
        this.maxSession = Duration.ofHours(maxSessionHours);
        this.reuseGrace = Duration.ofSeconds(graceSeconds);
    }

    /**
     * Start a new session (login). Returns the RAW refresh token.
     */
    @Transactional
    public String createSession(String username, String deviceId) {
        Instant now = Instant.now();
        return issue(username, deviceId, now, now);
    }

    /**
     * Rotate a refresh token. Returns empty when the token is unknown, revoked, expired,
     * past the absolute session cap, or a replay of an already-rotated token (in which case
     * every session of that user is revoked).
     */
    @Transactional
    public Optional<Rotation> rotate(String rawToken) {
        Instant now = Instant.now();

        Optional<RefreshToken> found = repository.findForUpdateByToken(hash(rawToken));
        if (found.isEmpty()) {
            return Optional.empty();
        }
        RefreshToken current = found.get();

        if (current.isRevoked()) {
            Instant rotatedAt = current.getRotatedAt();
            if (rotatedAt == null) {
                return Optional.empty();                      // revoked by logout
            }
            if (rotatedAt.plus(reuseGrace).isBefore(now)) {   // replay of a rotated token: assume theft
                revokeAllUserTokens(current.getUsername());
                return Optional.empty();
            }
            // Within the grace window (concurrent request or lost response): allow it.
        }

        if (!current.getExpiryDate().isAfter(now)) {
            return Optional.empty();                          // idle timeout passed
        }

        Instant sessionStart = current.getSessionStartedAt() != null
                ? current.getSessionStartedAt()
                : current.getCreatedAt();

        if (!sessionStart.plus(maxSession).isAfter(now)) {    // absolute session cap
            current.setRevoked(true);
            repository.save(current);
            return Optional.empty();
        }

        if (!current.isRevoked()) {
            current.setRevoked(true);
            current.setRotatedAt(now);
            repository.save(current);
        }

        String newRaw = issue(current.getUsername(), current.getDeviceId(), sessionStart, now);
        return Optional.of(new Rotation(current.getUsername(), newRaw));
    }

    @Transactional
    public void revoke(String rawToken) {
        repository.findByToken(hash(rawToken)).ifPresent(token -> {
            token.setRevoked(true);
            repository.save(token);
        });
    }

    @Transactional
    public void revokeAllUserTokens(String username) {
        List<RefreshToken> tokens = repository.findByUsername(username);
        for (RefreshToken token : tokens) {
            token.setRevoked(true);
        }
        repository.saveAll(tokens);
    }

    private String issue(String username, String deviceId, Instant sessionStart, Instant now) {
        String raw = generateSecureToken();

        Instant idleExpiry = now.plus(idleTimeout);
        Instant hardExpiry = sessionStart.plus(maxSession);

        RefreshToken token = new RefreshToken();
        token.setToken(hash(raw));
        token.setUsername(username);
        token.setDeviceId(deviceId);
        token.setCreatedAt(now);
        token.setSessionStartedAt(sessionStart);
        token.setExpiryDate(idleExpiry.isBefore(hardExpiry) ? idleExpiry : hardExpiry);
        token.setRevoked(false);
        repository.save(token);

        return raw;
    }

    private static String generateSecureToken() {
        byte[] randomBytes = new byte[64];
        RANDOM.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    private static String hash(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}