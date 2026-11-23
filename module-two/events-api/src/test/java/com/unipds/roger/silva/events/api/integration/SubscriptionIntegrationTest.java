package com.unipds.roger.silva.events.api.integration;

import com.unipds.roger.silva.events.api.dto.SubscriptionRequestDTO;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SubscriptionIntegrationTest extends IntegrationTestSupport {

    @Test
    void createsSubscriptionWithPersistedUserAndSession() throws Exception {
        var user = user("Ada", "ada.lovelace@example.test");
        var session = session(conference("Conferência"), "Sessão");

        mockMvc.perform(post("/api/subscription").contentType(JSON)
                        .content(json(new SubscriptionRequestDTO(user.getUserId(), session.getSessionId()))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.userId").value(user.getUserId()))
                .andExpect(jsonPath("$.session.sessionId").value(session.getSessionId()))
                .andExpect(jsonPath("$.uniqueId").isNotEmpty());
    }

    @Test
    void rejectsInvalidOrMissingSubscriptionReferencesWithoutPartialPersistence() throws Exception {
        var user = user("Ada", "ada.lovelace@example.test");
        var session = session(conference("Conferência"), "Sessão");

        mockMvc.perform(post("/api/subscription").contentType(JSON).content(json(Map.of("userId", user.getUserId()))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/subscription").contentType(JSON)
                        .content(json(new SubscriptionRequestDTO(999_999L, session.getSessionId()))))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/subscription").contentType(JSON)
                        .content(json(new SubscriptionRequestDTO(user.getUserId(), 999_999L))))
                .andExpect(status().isNotFound());

        assertTrue(subscriptionRepository.findAll().isEmpty());
    }

    @Test
    void deletesSubscriptionWithEmptyNoContentResponse() throws Exception {
        var user = user("Ada", "ada.lovelace@example.test");
        var session = session(conference("Conferência"), "Sessão");
        subscription(user, session);

        mockMvc.perform(delete("/api/subscription").contentType(JSON)
                        .content(json(new SubscriptionRequestDTO(user.getUserId(), session.getSessionId()))))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        assertTrue(subscriptionRepository.findAll().isEmpty());
    }

    @Test
    void listsAllSubscriptionsThroughHttp() throws Exception {
        var conference = conference("Conferência");
        var firstUser = user("Ada", "ada.lovelace@example.test");
        var secondUser = user("Grace", "grace.hopper@example.test");
        subscription(firstUser, session(conference, "Sessão A"));
        subscription(secondUser, session(conference, "Sessão B"));

        mockMvc.perform(get("/api/subscription"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void filtersSubscriptionsByUserAndReturnsNotFoundForMissingUser() throws Exception {
        var user = user("Ada", "ada.lovelace@example.test");
        subscription(user, session(conference("Conferência"), "Sessão"));

        mockMvc.perform(get("/api/subscription/user/{id}", user.getUserId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].user.userId").value(user.getUserId()));

        mockMvc.perform(get("/api/subscription/user/{id}", 999_999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void filtersSubscriptionsBySessionAndReturnsNotFoundForMissingSession() throws Exception {
        var session = session(conference("Conferência"), "Sessão");
        subscription(user("Ada", "ada.lovelace@example.test"), session);

        mockMvc.perform(get("/api/subscription/session/{id}", session.getSessionId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].session.sessionId").value(session.getSessionId()));

        mockMvc.perform(get("/api/subscription/session/{id}", 999_999L))
                .andExpect(status().isNotFound());
    }
}
