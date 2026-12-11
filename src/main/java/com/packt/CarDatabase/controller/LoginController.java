//package com.packt.CarDatabase.controller;
//
//import com.packt.CarDatabase.domain.AccountCredentials;
//import com.packt.CarDatabase.domain.AuthResponse;
//import com.packt.CarDatabase.domain.RefreshToken;
//import com.packt.CarDatabase.domain.RefreshTokenRequest;
//import com.packt.CarDatabase.service.JwtService;
//import com.packt.CarDatabase.service.RefreshTokenService;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//public class LoginController {
//
//    private final JwtService jwtService;
//    private final AuthenticationManager authenticationManager;
//    private final RefreshTokenService refreshTokenService;
//
//    public LoginController(
//            JwtService jwtService,
//            AuthenticationManager authenticationManager,
//            RefreshTokenService refreshTokenService) {
//
//        this.jwtService = jwtService;
//        this.authenticationManager = authenticationManager;
//        this.refreshTokenService = refreshTokenService;
//    }
//
//    @RequestMapping(value = "/login", method = RequestMethod.POST)
//    public ResponseEntity<AuthResponse> getToken(
//            @RequestBody AccountCredentials credentials) {
//
//        UsernamePasswordAuthenticationToken creds =
//                new UsernamePasswordAuthenticationToken(
//                        credentials.username(),
//                        credentials.password());
//
//        Authentication auth =
//                authenticationManager.authenticate(creds);
//
//        String accessToken =
//                jwtService.generateAccessToken(
//                        auth.getName());
//
//        RefreshToken refreshToken =
//                refreshTokenService.createRefreshToken(
//                        auth.getName(),
//                        "web");
//
//        return ResponseEntity.ok()
//                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
//                .header(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "Authorization")
//                .body(new AuthResponse(
//                        accessToken,
//                        refreshToken.getToken()));
//    }
//
//    @PostMapping("/auth/refresh")
//    public ResponseEntity<AuthResponse> refreshToken(
//            @RequestBody RefreshTokenRequest request) {
//
//        if (!refreshTokenService.validateRefreshToken(
//                request.refreshToken())) {
//
//            return ResponseEntity
//                    .status(401)
//                    .build();
//        }
//
//        RefreshToken current =
//                refreshTokenService
//                        .findByToken(
//                                request.refreshToken())
//                        .orElseThrow();
//
//        String accessToken =
//                jwtService.generateAccessToken(
//                        current.getUsername());
//
//        RefreshToken newRefreshToken =
//                refreshTokenService.rotateRefreshToken(
//                        request.refreshToken());
//
//        return ResponseEntity.ok(
//                new AuthResponse(
//                        accessToken,
//                        newRefreshToken.getToken()));
//    }
//
//
//    @PostMapping("/logout")
//    public ResponseEntity<Void> logout(
//            @RequestBody RefreshTokenRequest request) {
//
//        refreshTokenService.revokeRefreshToken(
//                request.refreshToken());
//
//        return ResponseEntity.ok().build();
//    }
//
//    @PostMapping("/logout-all")
//    public ResponseEntity<Void> logoutAll(
//            Authentication authentication) {
//
//        refreshTokenService.revokeAllUserTokens(
//                authentication.getName());
//
//        return ResponseEntity.ok().build();
//    }
//
//    @GetMapping("/auth/me")
//    public ResponseEntity<String> me(
//            Authentication authentication) {
//
//        return ResponseEntity.ok(
//                authentication.getName());
//    }
//}

package com.packt.CarDatabase.controller;

import com.packt.CarDatabase.domain.AccountCredentials;
import com.packt.CarDatabase.domain.AuthResponse;
import com.packt.CarDatabase.domain.UserInfo;
import com.packt.CarDatabase.service.JwtService;
import com.packt.CarDatabase.service.RefreshTokenService;
import com.packt.CarDatabase.service.RefreshTokenService.Rotation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@RestController
public class LoginController {

    private static final String REFRESH_COOKIE = "refresh_token";
    private static final String XHR_HEADER = "X-Requested-With";

    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;
    private final UserDetailsService userDetailsService;
    private final boolean cookieSecure;

    public LoginController(
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            RefreshTokenService refreshTokenService,
            UserDetailsService userDetailsService,
            @Value("${app.auth.cookie-secure:false}") boolean cookieSecure) {

        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.refreshTokenService = refreshTokenService;
        this.userDetailsService = userDetailsService;
        this.cookieSecure = cookieSecure;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AccountCredentials credentials) {

        Authentication auth;
        try {
            auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            credentials.username(),
                            credentials.password()));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String accessToken =
                jwtService.generateAccessToken(auth.getName(), auth.getAuthorities());
        String refreshToken =
                refreshTokenService.createSession(auth.getName(), "web");

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie(refreshToken).toString())
                .body(new AuthResponse(
                        accessToken,
                        UserInfo.of(auth.getName(), auth.getAuthorities())));
    }

    @PostMapping("/auth/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            @RequestHeader(name = XHR_HEADER, required = false) String requestedWith) {

        requireXhr(requestedWith);

        if (refreshToken == null || refreshToken.isBlank()) {
            return unauthorized();
        }

        Optional<Rotation> rotation = refreshTokenService.rotate(refreshToken);
        if (rotation.isEmpty()) {
            return unauthorized();
        }

        UserDetails user;
        try {
            user = userDetailsService.loadUserByUsername(rotation.get().username());
        } catch (UsernameNotFoundException ex) {
            // The account was deleted since login.
            refreshTokenService.revokeAllUserTokens(rotation.get().username());
            return unauthorized();
        }

        String accessToken =
                jwtService.generateAccessToken(user.getUsername(), user.getAuthorities());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie(rotation.get().rawToken()).toString())
                .body(new AuthResponse(
                        accessToken,
                        UserInfo.of(user.getUsername(), user.getAuthorities())));
    }

    /**
     * Works with an expired access token: it only needs the refresh cookie.
     */
    @PostMapping("/auth/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            @RequestHeader(name = XHR_HEADER, required = false) String requestedWith) {

        requireXhr(requestedWith);

        if (refreshToken != null && !refreshToken.isBlank()) {
            refreshTokenService.revoke(refreshToken);
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, clearedCookie().toString())
                .build();
    }

    @PostMapping("/auth/logout-all")
    public ResponseEntity<Void> logoutAll(Authentication authentication) {

        refreshTokenService.revokeAllUserTokens(authentication.getName());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, clearedCookie().toString())
                .build();
    }

    @GetMapping("/auth/me")
    public ResponseEntity<UserInfo> me(Authentication authentication) {
        return ResponseEntity.ok(
                UserInfo.of(authentication.getName(), authentication.getAuthorities()));
    }

    // ---- helpers -------------------------------------------------------------------------

    /**
     * A cross-site form or plain <img>/<a> request can't add a custom header, and a cross-origin
     * fetch with one triggers a CORS preflight that only the allowed origin passes.
     */
    private static void requireXhr(String requestedWith) {
        if (requestedWith == null || requestedWith.isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Missing " + XHR_HEADER + " header");
        }
    }

    private ResponseEntity<AuthResponse> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header(HttpHeaders.SET_COOKIE, clearedCookie().toString())
                .build();
    }

    /**
     * Session cookie (no Max-Age): gone when the browser closes. The server enforces the real limits.
     */
    private ResponseCookie refreshCookie(String value) {
        return ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Strict")
                .path("/auth")
                .build();
    }

    private ResponseCookie clearedCookie() {
        return ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Strict")
                .path("/auth")
                .maxAge(0)
                .build();
    }
}
