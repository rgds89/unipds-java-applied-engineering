package com.unipds.roger.silva.events.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SessionRequestDTO(
        @NotBlank(message = "Title cannot be blank or null")
        String title,
        @NotNull(message = "Conference id cannot be null")
        Long conferenceId) {
}
