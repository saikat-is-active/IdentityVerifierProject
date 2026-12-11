package com.project.UserService.config;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import org.springframework.core.convert.converter.Converter;

@Component
public class KeycloakRoleConverter
        implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {

        Map<String, Object> realmAccess =
                (Map<String, Object>) jwt.getClaim("realm_access");

        if (realmAccess == null) {
            return List.of();
        }

        List<String> roles =
                (List<String>) realmAccess.get("roles");

        return roles.stream()
        .map(role -> (GrantedAuthority)
                new SimpleGrantedAuthority("ROLE_" + role))
        .toList();
    }
}
