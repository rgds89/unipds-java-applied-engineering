package com.unipds.roger.silva.events.api.controller;

import com.unipds.roger.silva.events.api.dto.SessionRequestDTO;
import com.unipds.roger.silva.events.api.model.Conference;
import com.unipds.roger.silva.events.api.model.Session;
import com.unipds.roger.silva.events.api.service.ISessionService;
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
class SessionControllerTest {

    @Mock
    private ISessionService sessionService;

    @InjectMocks
    private SessionController controller;

    @Test
    void addSessionReturnsCreatedWithNestedConference() {
        var request = new SessionRequestDTO("Opening keynote", 10L);
        var session = session(11L, "Opening keynote", 10L, "Java Summit");
        when(sessionService.addSession(request)).thenReturn(session);

        var response = controller.addSession(request);

        assertSessionResponse(HttpStatus.CREATED, response.getStatusCode(), response.getBody(), 11L, "Opening keynote", 10L, "Java Summit");
        verify(sessionService).addSession(request);
    }

    @Test
    void updateSessionReturnsOkWithNestedConference() {
        var request = new SessionRequestDTO("Updated keynote", 10L);
        var session = session(12L, "Updated keynote", 10L, "Java Summit");
        when(sessionService.updateSession(request, 12L)).thenReturn(session);

        var response = controller.updateSession(request, 12L);

        assertSessionResponse(HttpStatus.OK, response.getStatusCode(), response.getBody(), 12L, "Updated keynote", 10L, "Java Summit");
        verify(sessionService).updateSession(request, 12L);
    }

    @Test
    void getSessionByIdReturnsOkWithNestedConference() {
        when(sessionService.getSessionById(13L)).thenReturn(session(13L, "Architecture", 20L, "Cloud Conf"));

        var response = controller.getSessionById(13L);

        assertSessionResponse(HttpStatus.OK, response.getStatusCode(), response.getBody(), 13L, "Architecture", 20L, "Cloud Conf");
        verify(sessionService).getSessionById(13L);
    }

    @Test
    void getAllSessionReturnsMappedSessions() {
        when(sessionService.getAllSession()).thenReturn(List.of(
                session(14L, "Testing", 30L, "Quality Conf"), session(15L, "Security", 31L, "Safe Conf")));

        var response = controller.getAllSession();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(14L, response.getBody().getFirst().sessionId());
        assertEquals("Quality Conf", response.getBody().getFirst().conference().name());
        assertEquals(31L, response.getBody().get(1).conference().conferenceId());
        verify(sessionService).getAllSession();
    }

    private void assertSessionResponse(HttpStatus expectedStatus, HttpStatusCode actualStatus,
                                       com.unipds.roger.silva.events.api.dto.SessionResponseDTO response,
                                       Long id, String title, Long conferenceId, String conferenceName) {
        assertEquals(expectedStatus, actualStatus);
        assertNotNull(response);
        assertEquals(id, response.sessionId());
        assertEquals(title, response.title());
        assertEquals(LocalDate.of(2026, 11, 23), response.startDate());
        assertEquals(LocalDateTime.of(2026, 11, 23, 9, 30), response.startTime());
        assertEquals(conferenceId, response.conference().conferenceId());
        assertEquals(conferenceName, response.conference().name());
    }

    private Session session(Long id, String title, Long conferenceId, String conferenceName) {
        return new Session(id, title, LocalDate.of(2026, 11, 23), LocalDateTime.of(2026, 11, 23, 9, 30),
                new Conference(conferenceId, conferenceName, "Conference address"));
    }
}
