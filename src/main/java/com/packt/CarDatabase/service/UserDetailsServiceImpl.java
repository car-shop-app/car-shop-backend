package com.packt.CarDatabase.service;

import com.packt.CarDatabase.domain.AppUser;
import com.packt.CarDatabase.repository.AppUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final AppUserRepository appUserRepository;

    public UserDetailsServiceImpl(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Username not found"));

        return User.withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities(toAuthority(user.getRole()))   // was hardcoded roles("USER")
                .build();
    }

    /**
     * "admin", "ADMIN" and "ROLE_ADMIN" all become ROLE_ADMIN.
     */
    private static String toAuthority(String role) {
        String r = (role == null || role.isBlank()) ? "USER" : role.trim().toUpperCase();
        return r.startsWith("ROLE_") ? r : "ROLE_" + r;
    }
}