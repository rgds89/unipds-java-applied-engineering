package com.unipds.roger.silva.events.api.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.unipds.roger.silva.events.api.exception.NotFoundException;
import com.unipds.roger.silva.events.api.service.authentication.MyUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class SecurityFilterJwt extends OncePerRequestFilter {
    private static final String BEARER_PREFIX = "Bearer ";

    private final MyUserDetailsService myUserDetailsService;
    private final DadosTokenJWT tokenJwt;

    public SecurityFilterJwt(MyUserDetailsService myUserDetailsService, DadosTokenJWT tokenJwt) {
        this.myUserDetailsService = myUserDetailsService;
        this.tokenJwt = tokenJwt;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = getToken(request);
        if (token != null) {
            authenticate(token);
        }
        filterChain.doFilter(request, response);
    }

    private void authenticate(String token) {
        try {
            String email = tokenJwt.validateToken(token);
            if (StringUtils.hasText(email)) {
                var user = myUserDetailsService.loadUserByUsername(email);
                var context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities()));
                SecurityContextHolder.setContext(context);
            }
        } catch (JWTVerificationException | NotFoundException ignored) {
            // A cadeia de segurança aplica as regras de acesso à requisição anônima.
        }
    }

    private String getToken(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            return null;
        }
        return authorization.substring(BEARER_PREFIX.length()).trim();
    }
}
