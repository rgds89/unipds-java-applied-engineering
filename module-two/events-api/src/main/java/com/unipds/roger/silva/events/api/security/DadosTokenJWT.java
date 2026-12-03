package com.unipds.roger.silva.events.api.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;


@Component
public class DadosTokenJWT {
    @Value("${event.api.secret}:12345")
    private String secret;

    private static final long EXPIRATION = 5 * 60 * 1000; // 5 minutos

    public String generateToken(String login) {
        return JWT.create()
                .withSubject(login)
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRATION))
                .sign(Algorithm.HMAC256(secret));
    }

    public String validateToken(String token) {
        DecodedJWT jwt = JWT.require(Algorithm.HMAC256(secret))
                .build()
                .verify(token);
        return jwt.getSubject(); // retorna o usuário
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        String username = validateToken(token);
        return (username.equals(userDetails.getUsername()));
    }
}
