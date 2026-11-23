package com.unipds.roger.silva.events.api.dto;

import jakarta.validation.constraints.NotNull;

public record SubscriptionRequestDTO(
        @NotNull
        Long userId,

        @NotNull
        Long sessionId) {
}
