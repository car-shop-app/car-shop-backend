//package com.packt.CarDatabase;
//
//import com.packt.CarDatabase.service.JwtService;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.http.HttpHeaders;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Component;
//import org.springframework.web.filter.OncePerRequestFilter;
//
//import java.io.IOException;
//import java.util.Collections;
//
//@Component
//public class AuthenticationFilter extends OncePerRequestFilter {
//
//    private final JwtService jwtService;
//
//    public AuthenticationFilter(JwtService jwtService) {
//        this.jwtService = jwtService;
//    }
//
//    @Override
//    protected void doFilterInternal(
//            HttpServletRequest request,
//            HttpServletResponse response,
//            FilterChain filterChain)
//            throws ServletException, IOException {
//
//        String authHeader =
//                request.getHeader(HttpHeaders.AUTHORIZATION);
//
//        if (authHeader == null ||
//                !authHeader.startsWith("Bearer ")) {
//
//            filterChain.doFilter(request, response);
//            return;
//        }
//
//        String token = authHeader.substring(7);
//
//        if (!jwtService.isValid(token)) {
//            filterChain.doFilter(request, response);
//            return;
//        }
//
//        String user = jwtService.extractUsername(token);
//
//        Authentication authentication =
//                new UsernamePasswordAuthenticationToken(
//                        user,
//                        null,
//                        Collections.emptyList());
//
//        SecurityContextHolder.getContext()
//                .setAuthentication(authentication);
//
//        filterChain.doFilter(request, response);
//    }
//}

package com.packt.CarDatabase;

import com.packt.CarDatabase.service.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
public class AuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public AuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        Optional<Claims> claims = jwtService.parse(authHeader.substring(7));

        if (claims.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        claims.get().getSubject(),
                        null,
                        jwtService.extractAuthorities(claims.get()));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }
}