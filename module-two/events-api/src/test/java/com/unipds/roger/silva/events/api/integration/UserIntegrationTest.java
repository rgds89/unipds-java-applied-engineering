package com.unipds.roger.silva.events.api.integration;

import com.unipds.roger.silva.events.api.dto.UserRequestDTO;
import com.unipds.roger.silva.events.api.security.DadosTokenJWT;
import com.unipds.roger.silva.events.api.service.IUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserIntegrationTest extends IntegrationTestSupport {

    @Autowired
    private IUserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private DadosTokenJWT tokens;

    @Test
    void createsUserWithHashedPasswordAndUsesJwtToAccessProtectedRoute() throws Exception {
        var registration = new UserRequestDTO("Ada", "ada.lovelace@example.test", "senha-de-teste");
        mockMvc.perform(post("/api/user").contextPath("/api").contentType(JSON)
                        .content(json(registration)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").isNumber())
                .andExpect(jsonPath("$.email").value(registration.email()))
                .andExpect(jsonPath("$.userPassword").doesNotExist());

        String storedPassword = userRepository.findByEmail(registration.email()).orElseThrow().getUserPassword();
        assertNotEquals(registration.userPassword(), storedPassword);
        assertTrue(passwordEncoder.matches(registration.userPassword(), storedPassword));

        var login = new UserRequestDTO(null, registration.email(), registration.userPassword());
        String jwt = mockMvc.perform(post("/api/auth/login").contextPath("/api").contentType(JSON)
                        .content(json(login)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertEquals(registration.email(), tokens.validateToken(jwt));

        mockMvc.perform(get("/api/user").contextPath("/api")
                        .header("Authorization", "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value(registration.email()));

        mockMvc.perform(get("/api/user").contextPath("/api")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/user").contextPath("/api"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsInvalidRegistrationPayloads() throws Exception {
        mockMvc.perform(post("/api/user").contextPath("/api").contentType(JSON)
                        .content(json(new UserRequestDTO("", "curto", ""))))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/user").contextPath("/api").contentType(JSON)
                        .content(json(new UserRequestDTO("Ada", "ada.lovelace@example.test", "á".repeat(37)))))
                .andExpect(status().isBadRequest());

        assertEquals(0, userRepository.count());
    }

    @Test
    void updateReplacesLegacyPasswordWithBcryptHash() {
        var user = user("Ada", "ada.lovelace@example.test");
        var updated = new UserRequestDTO(user.getName(), user.getEmail(), "nova-senha");

        userService.updateUser(updated, user.getUserId());

        String storedPassword = userRepository.findById(user.getUserId()).orElseThrow().getUserPassword();
        assertTrue(passwordEncoder.matches(updated.userPassword(), storedPassword));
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
