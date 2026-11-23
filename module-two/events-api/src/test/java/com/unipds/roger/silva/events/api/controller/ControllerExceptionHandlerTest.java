package com.unipds.roger.silva.events.api.controller;

import com.unipds.roger.silva.events.api.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ControllerExceptionHandlerTest {

    private final ControllerExceptionHandler controllerExceptionHandler = new ControllerExceptionHandler();

    @Test
    void handlerNotFoundExceptionReturnsNotFoundWithOriginalMessage() {
        var response = controllerExceptionHandler.handlerNotFoundException(new NotFoundException("Conference 42 was not found"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Conference 42 was not found", response.getBody().message());
    }
}
