package com.unipds.roger.silva.events.api.service;

import com.unipds.roger.silva.events.api.dto.SessionRequestDTO;
import com.unipds.roger.silva.events.api.model.Session;

import java.util.List;

public interface ISessionService {
    Session addSession(SessionRequestDTO dto);

    Session updateSession(SessionRequestDTO dto, Long id);

    void deleteSession(Long id);

    Session getSessionById(Long id);

    List<Session> getAllSession();
}
