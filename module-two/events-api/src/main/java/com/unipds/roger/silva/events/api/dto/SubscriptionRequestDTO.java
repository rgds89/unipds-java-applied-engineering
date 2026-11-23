package com.unipds.roger.silva.events.api.dto;

import jakarta.validation.constraints.NotBlank;

public record SubscriptionRequestDTO(
        @NotBlank
        Long userId,

        @NotBlank
        Long sessionId) {
}
