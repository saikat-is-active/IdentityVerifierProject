package com.project.UserService.utils;

import java.util.Base64;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

@Component
public class JwtUtil {

    public Claims extractClaims(String token) {

        String[] chunks = token.split("\\.");

        String payload = new String(
                Base64.getUrlDecoder()
                        .decode(chunks[1]));

        ObjectMapper mapper = new ObjectMapper();

        try {

            Map<String, Object> body = mapper.readValue(
                    payload,
                    Map.class);

            Claims claims = Jwts.claims()
                    .add(body)
                    .build();

            return claims;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
