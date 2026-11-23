package com.unipds.roger.silva.events.api.controller;

import com.unipds.roger.silva.events.api.dto.SessionRequestDTO;
import com.unipds.roger.silva.events.api.dto.SessionResponseDTO;
import com.unipds.roger.silva.events.api.service.ISessionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SessionController {

    private final ISessionService sessionService;

    public SessionController(ISessionService sessionService){this.sessionService = sessionService;}

    @PostMapping("/session")
    public ResponseEntity<SessionResponseDTO> addSession(@RequestBody @Valid SessionRequestDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(SessionResponseDTO.fromEntityToDto(sessionService.addSession(dto)));
    }

    @PutMapping("/session/{id}")
    public ResponseEntity<SessionResponseDTO> updateSession(@RequestBody @Valid SessionRequestDTO dto, @PathVariable Long id){
        return ResponseEntity.ok(SessionResponseDTO.fromEntityToDto(sessionService.updateSession(dto, id)));
    }

    @GetMapping("/session/{id}")
    public ResponseEntity<SessionResponseDTO> getSessionById(@PathVariable Long id){
        return ResponseEntity.ok(SessionResponseDTO.fromEntityToDto(sessionService.getSessionById(id)));
    }

    @GetMapping("/session")
    public ResponseEntity<List<SessionResponseDTO>> getAllSession (){
        return ResponseEntity.ok(sessionService.getAllSession().stream().map(SessionResponseDTO::fromEntityToDto).toList());
    }
}
