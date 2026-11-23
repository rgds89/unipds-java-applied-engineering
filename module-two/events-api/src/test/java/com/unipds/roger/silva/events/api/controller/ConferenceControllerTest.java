package com.unipds.roger.silva.events.api.controller;

import com.unipds.roger.silva.events.api.dto.ConferenceRequestDTO;
import com.unipds.roger.silva.events.api.model.Conference;
import com.unipds.roger.silva.events.api.service.IConferenceService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConferenceControllerTest {

    @Mock
    private IConferenceService conferenceService;

    @InjectMocks
    private ConferenceController controller;

    @Test
    void addConferenceReturnsCreatedMappedConference() {
        var request = new ConferenceRequestDTO("Java Summit", "Sao Paulo");
        var conference = conference(1L, "Java Summit", "Sao Paulo");
        when(conferenceService.addConference(request)).thenReturn(conference);

        var response = controller.addConference(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().conferenceId());
        assertEquals("Java Summit", response.getBody().name());
        assertEquals("Sao Paulo", response.getBody().address());
        verify(conferenceService).addConference(request);
    }

    @Test
    void updateConferenceReturnsOkMappedConference() {
        var request = new ConferenceRequestDTO("Spring Summit", "Rio");
        var conference = conference(2L, "Spring Summit", "Rio");
        when(conferenceService.updateConference(request, 2L)).thenReturn(conference);

        var response = controller.updateConference(request, 2L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2L, response.getBody().conferenceId());
        assertEquals("Spring Summit", response.getBody().name());
        assertEquals("Rio", response.getBody().address());
        verify(conferenceService).updateConference(request, 2L);
    }

    @Test
    void deleteConferenceReturnsNoContentSuccessMessage() {
        var response = controller.deleteConference(3L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Deleted success", ReflectionTestUtils.getField(response.getBody(), "message"));
        verify(conferenceService).deleteConference(3L);
    }

    @Test
    void getConferenceByIdReturnsOkMappedConference() {
        when(conferenceService.getConferenceById(4L)).thenReturn(conference(4L, "Cloud Conf", "Curitiba"));

        var response = controller.getConferenceById(4L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(4L, response.getBody().conferenceId());
        assertEquals("Cloud Conf", response.getBody().name());
        assertEquals("Curitiba", response.getBody().address());
        verify(conferenceService).getConferenceById(4L);
    }

    @Test
    void getAllConferenceReturnsMappedConferences() {
        when(conferenceService.getAllConference()).thenReturn(List.of(
                conference(5L, "Dev Days", "Recife"), conference(6L, "Data Days", "Salvador")));

        var response = controller.getAllConference();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(5L, response.getBody().getFirst().conferenceId());
        assertEquals("Dev Days", response.getBody().getFirst().name());
        assertEquals("Salvador", response.getBody().get(1).address());
        verify(conferenceService).getAllConference();
    }

    private Conference conference(Long id, String name, String address) {
        return new Conference(id, name, address);
    }
}
