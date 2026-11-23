package com.unipds.roger.silva.events.api.integration;

import com.unipds.roger.silva.events.api.dto.SessionRequestDTO;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SessionIntegrationTest extends IntegrationTestSupport {

    @Test
    void createsSessionWithExistingConferenceAndReturnsNotFoundForMissingConference() throws Exception {
        var conference = conference("Conferência");

        mockMvc.perform(post("/api/session").contentType(JSON)
                        .content(json(new SessionRequestDTO("Abertura", conference.getConferenceId()))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sessionId").isNumber())
                .andExpect(jsonPath("$.title").value("Abertura"))
                .andExpect(jsonPath("$.conference.conferenceId").value(conference.getConferenceId()));

        mockMvc.perform(post("/api/session").contentType(JSON)
                        .content(json(new SessionRequestDTO("Sem conferência", 999_999L))))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/session").contentType(JSON).content("{\"title\":\"Sem identificador\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updatesSessionAndReturnsNotFoundForMissingSession() throws Exception {
        var session = session(conference("Conferência"), "Original");

        mockMvc.perform(put("/api/session/{id}", session.getSessionId()).contentType(JSON)
                        .content(json(new SessionRequestDTO("Atualizada", session.getConference().getConferenceId()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value(session.getSessionId()))
                .andExpect(jsonPath("$.title").value("Atualizada"));

        mockMvc.perform(put("/api/session/{id}", 999_999L).contentType(JSON)
                        .content(json(new SessionRequestDTO("Ausente", session.getConference().getConferenceId()))))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/session/{id}", session.getSessionId()).contentType(JSON)
                        .content(json(new SessionRequestDTO("Referência ausente", 999_999L))))
                .andExpect(status().isNotFound());
    }

    @Test
    void getsSessionByIdAndReturnsItsConference() throws Exception {
        var conference = conference("Conferência");
        var session = session(conference, "Sessão");

        mockMvc.perform(get("/api/session/{id}", session.getSessionId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value(session.getSessionId()))
                .andExpect(jsonPath("$.conference.name").value("Conferência"));

        mockMvc.perform(get("/api/session/{id}", 999_999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void listsSessionsThroughHttp() throws Exception {
        var conference = conference("Conferência");
        session(conference, "Primeira");
        session(conference, "Segunda");

        mockMvc.perform(get("/api/session"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].conference.conferenceId").value(conference.getConferenceId()));
    }
}
