package com.unipds.roger.silva.events.api.controller;

import com.unipds.roger.silva.events.api.dto.SubscriptionRequestDTO;
import com.unipds.roger.silva.events.api.model.Conference;
import com.unipds.roger.silva.events.api.model.Session;
import com.unipds.roger.silva.events.api.model.Subscription;
import com.unipds.roger.silva.events.api.model.SubscriptionId;
import com.unipds.roger.silva.events.api.model.User;
import com.unipds.roger.silva.events.api.service.ISubscriptionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscriptionControllerTest {

    @Mock
    private ISubscriptionService subscriptionService;

    @InjectMocks
    private SubscriptionController controller;

    @Test
    void addSubscriptionReturnsCreatedMappedCompositeSubscription() {
        var request = new SubscriptionRequestDTO(1L, 2L);
        when(subscriptionService.addSubscription(request)).thenReturn(subscription(1L, 2L, "Ada", "Keynote", "sub-1", 4));

        var response = controller.addSubscription(request);

        assertSubscription(HttpStatus.CREATED, response.getStatusCode(), response.getBody(), 1L, 2L, "Ada", "Keynote", "sub-1", 4);
        verify(subscriptionService).addSubscription(request);
    }

    @Test
    void getSubscriptionByUserReturnsMappedCompositeSubscriptions() {
        when(subscriptionService.getByUser(3L)).thenReturn(List.of(subscription(3L, 4L, "Grace", "Databases", "sub-2", 5)));

        var response = controller.getSubscriptionByUser(3L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertSubscription(HttpStatus.OK, HttpStatus.OK, response.getBody().getFirst(), 3L, 4L, "Grace", "Databases", "sub-2", 5);
        verify(subscriptionService).getByUser(3L);
    }

    @Test
    void getSubscriptionBySessionReturnsMappedCompositeSubscriptions() {
        when(subscriptionService.getBySession(6L)).thenReturn(List.of(subscription(5L, 6L, "Linus", "Linux", "sub-3", 6)));

        var response = controller.getSubscriptionBySession(6L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertSubscription(HttpStatus.OK, HttpStatus.OK, response.getBody().getFirst(), 5L, 6L, "Linus", "Linux", "sub-3", 6);
        verify(subscriptionService).getBySession(6L);
    }

    private void assertSubscription(HttpStatus expectedStatus, HttpStatusCode actualStatus,
                                    com.unipds.roger.silva.events.api.dto.SubscriptionResponseDTO response,
                                    Long userId, Long sessionId, String userName, String sessionTitle, String uniqueId, int level) {
        assertEquals(expectedStatus, actualStatus);
        assertNotNull(response);
        assertEquals(userId, response.user().userId());
        assertEquals(userName, response.user().name());
        assertEquals(sessionId, response.session().sessionId());
        assertEquals(sessionTitle, response.session().title());
        assertEquals("Conference " + sessionId, response.session().conference().name());
        assertEquals(uniqueId, response.uniqueId());
        assertEquals(LocalDateTime.of(2026, 11, 23, 10, 0), response.createdAt());
        assertEquals(level, response.level());
    }

    private Subscription subscription(Long userId, Long sessionId, String userName, String sessionTitle, String uniqueId, int level) {
        var user = new User(userId, userName, userName.toLowerCase() + "@example.com", "secret");
        var conference = new Conference(100L + sessionId, "Conference " + sessionId, "Sao Paulo");
        var session = new Session(sessionId, sessionTitle, LocalDate.of(2026, 11, 23), LocalDateTime.of(2026, 11, 23, 9, 30), conference);
        return new Subscription(new SubscriptionId(user, session), uniqueId, LocalDateTime.of(2026, 11, 23, 10, 0), level);
    }
}
