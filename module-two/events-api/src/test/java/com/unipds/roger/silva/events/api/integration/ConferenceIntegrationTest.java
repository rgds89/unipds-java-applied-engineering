package com.unipds.roger.silva.events.api.integration;

import com.unipds.roger.silva.events.api.dto.ConferenceRequestDTO;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ConferenceIntegrationTest extends IntegrationTestSupport {

    @Test
    void createsConferenceThroughHttp() throws Exception {
        mockMvc.perform(post("/api/conference").contentType(JSON)
                        .content(json(new ConferenceRequestDTO("Java Summit", "São Paulo"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.conferenceId").isNumber())
                .andExpect(jsonPath("$.name").value("Java Summit"))
                .andExpect(jsonPath("$.address").value("São Paulo"));
    }

    @Test
    void updatesConferenceThroughHttpAndReturnsNotFoundForMissingId() throws Exception {
        var conference = conference("Original");

        mockMvc.perform(put("/api/conference/{id}", conference.getConferenceId()).contentType(JSON)
                        .content(json(new ConferenceRequestDTO("Atualizada", "Recife"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conferenceId").value(conference.getConferenceId()))
                .andExpect(jsonPath("$.name").value("Atualizada"));

        mockMvc.perform(put("/api/conference/{id}", 999_999L).contentType(JSON)
                        .content(json(new ConferenceRequestDTO("Ausente", "Recife"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletesConferenceWithEmptyNoContentResponse() throws Exception {
        var conference = conference("Para apagar");

        mockMvc.perform(delete("/api/conference/{id}", conference.getConferenceId()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void getsConferenceByIdAndReturnsNotFoundForMissingId() throws Exception {
        var conference = conference("Consulta");

        mockMvc.perform(get("/api/conference/{id}", conference.getConferenceId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conferenceId").value(conference.getConferenceId()))
                .andExpect(jsonPath("$.name").value("Consulta"));

        mockMvc.perform(get("/api/conference/{id}", 999_999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void listsConferencesThroughHttp() throws Exception {
        conference("Primeira");
        conference("Segunda");

        mockMvc.perform(get("/api/conference"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Primeira"))
                .andExpect(jsonPath("$[1].name").value("Segunda"));
    }
}
