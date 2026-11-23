package com.unipds.roger.silva.events.api.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.unipds.roger.silva.events.api.model.Conference;
import com.unipds.roger.silva.events.api.model.Session;
import com.unipds.roger.silva.events.api.model.Subscription;
import com.unipds.roger.silva.events.api.model.SubscriptionId;
import com.unipds.roger.silva.events.api.model.User;
import com.unipds.roger.silva.events.api.repository.ConferenceRepository;
import com.unipds.roger.silva.events.api.repository.SessionRepository;
import com.unipds.roger.silva.events.api.repository.SubscriptionRepository;
import com.unipds.roger.silva.events.api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class IntegrationTestSupport {

    protected static final MediaType JSON = MediaType.APPLICATION_JSON;

    @Autowired
    protected MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    protected ConferenceRepository conferenceRepository;

    @Autowired
    protected SessionRepository sessionRepository;

    @Autowired
    protected SubscriptionRepository subscriptionRepository;

    @Autowired
    protected UserRepository userRepository;

    @BeforeEach
    void cleanDatabase() {
        subscriptionRepository.deleteAllInBatch();
        sessionRepository.deleteAllInBatch();
        conferenceRepository.deleteAllInBatch();
        userRepository.deleteAllInBatch();
    }

    protected Conference conference(String name) {
        return conferenceRepository.save(Conference.create(name, "Rua de Teste, 1"));
    }

    protected Session session(Conference conference, String title) {
        return sessionRepository.save(new Session(null, title, LocalDate.of(2026, 11, 23),
                LocalDateTime.of(2026, 11, 23, 9, 30), conference));
    }

    protected User user(String name, String email) {
        return userRepository.save(User.create(name, email, "senha-segura"));
    }

    protected Subscription subscription(User user, Session session) {
        return subscriptionRepository.save(new Subscription(SubscriptionId.create(user, session), "subscription-test-" + user.getUserId() + "-" + session.getSessionId(),
                LocalDateTime.of(2026, 11, 23, 10, 0), 1));
    }

    protected String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }
}
