package com.unipds.roger.silva.events.api.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;


public record UserRequestDTO(
        @NotBlank(message = "Name cannot be blank or null")
        String name,

        @NotBlank(message = "Email cannot be blank or null")
        @Size(min = 20, max = 100, message = "The email must be between 20 and 100 characters long.")
        String email,

        @NotBlank(message = "Password cannot be blank or null")
        String userPassword) {

    @AssertTrue(message = "The password must be at most 72 bytes in UTF-8.")
    @JsonIgnore
    public boolean isPasswordLengthValid() {
        return userPassword == null || userPassword.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
