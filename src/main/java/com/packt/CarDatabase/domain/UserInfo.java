package com.packt.CarDatabase.domain;

import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.List;

public record UserInfo(String username, List<String> authorities) {

    public static UserInfo of(String username, Collection<? extends GrantedAuthority> authorities) {
        return new UserInfo(
                username,
                authorities.stream().map(GrantedAuthority::getAuthority).toList());
    }
}