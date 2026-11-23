package com.unipds.roger.silva.events.api.integration;

import com.unipds.roger.silva.events.api.dto.UserRequestDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserIntegrationTest extends IntegrationTestSupport {

    @Test
    void createsUserAndRejectsInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/user").contentType(JSON)
                        .content(json(new UserRequestDTO("Ada", "ada.lovelace@example.test", "senha"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").isNumber())
                .andExpect(jsonPath("$.email").value("ada.lovelace@example.test"));

        mockMvc.perform(post("/api/user").contentType(JSON)
                        .content(json(new UserRequestDTO("", "curto", ""))))
                .andExpect(status().isBadRequest());

        assertTrue(userRepository.findAll().stream().allMatch(user -> user.getName().equals("Ada")));
    }

    @Test
    void updatesUserAndReturnsNotFoundForMissingId() throws Exception {
        var user = user("Ada", "ada.lovelace@example.test");
        var updated = new UserRequestDTO("Ada Augusta", "ada.augusta@example.test", "nova-senha");

        mockMvc.perform(put("/api/user/{id}", user.getUserId()).contentType(JSON).content(json(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(user.getUserId()))
                .andExpect(jsonPath("$.name").value("Ada Augusta"));

        mockMvc.perform(put("/api/user/{id}", 999_999L).contentType(JSON).content(json(updated)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletesUserWithEmptyNoContentResponse() throws Exception {
        var user = user("Ada", "ada.lovelace@example.test");

        mockMvc.perform(delete("/api/user/{id}", user.getUserId()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        assertTrue(userRepository.findById(user.getUserId()).isEmpty());
    }

    @Test
    void getsUserByIdAndReturnsNotFoundForMissingId() throws Exception {
        var user = user("Ada", "ada.lovelace@example.test");

        mockMvc.perform(get("/api/user/{id}", user.getUserId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(user.getUserId()));

        mockMvc.perform(get("/api/user/{id}", 999_999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void listsUsersThroughHttp() throws Exception {
        user("Ada", "ada.lovelace@example.test");
        user("Grace", "grace.hopper@example.test");

        mockMvc.perform(get("/api/user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getsUserByNameThroughDedicatedRoute() throws Exception {
        user("Ada", "ada.lovelace@example.test");

        mockMvc.perform(get("/api/user/name/{name}", "Ada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ada"));

        mockMvc.perform(get("/api/user/name/{name}", "Ausente"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getsUserByEmailThroughDedicatedRouteAndReturnsNotFoundForMissingEmail() throws Exception {
        var user = user("Ada", "ada.lovelace@example.test");

        mockMvc.perform(get("/api/user/email/{email}", user.getEmail()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(user.getEmail()));

        mockMvc.perform(get("/api/user/email/{email}", "ausente@example.test"))
                .andExpect(status().isNotFound());
    }
}
