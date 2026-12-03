package com.unipds.roger.silva.events.api.controller;

import com.unipds.roger.silva.events.api.dto.UserRequestDTO;
import com.unipds.roger.silva.events.api.dto.UserResponseDTO;
import com.unipds.roger.silva.events.api.security.DadosTokenJWT;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private AuthenticationManager authenticationManager;
    private DadosTokenJWT dadosTokenJWT;

    public AuthController(AuthenticationManager authenticationManager, DadosTokenJWT dadosTokenJWT) {
        this.authenticationManager = authenticationManager;
        this.dadosTokenJWT = dadosTokenJWT;
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody UserRequestDTO dto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.email(), dto.userPassword())
        );

        if (authentication.isAuthenticated()) {
            return ResponseEntity.ok(dadosTokenJWT.generateToken(dto.email()));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
