package com.unipds.roger.silva.events.api.controller;

import com.unipds.roger.silva.events.api.dto.SubscriptionRequestDTO;
import com.unipds.roger.silva.events.api.dto.SubscriptionResponseDTO;
import com.unipds.roger.silva.events.api.model.Subscription;
import com.unipds.roger.silva.events.api.service.ISubscriptionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SubscriptionController {

    private final ISubscriptionService subscriptionService;

    public SubscriptionController(ISubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping("/subscription")
    public ResponseEntity<SubscriptionResponseDTO> addSubscription(@RequestBody @Valid SubscriptionRequestDTO subscriptionRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(SubscriptionResponseDTO.fromEntityToDto(subscriptionService.addSubscription(subscriptionRequestDTO)));
    }

    @DeleteMapping("/subscription")
    public ResponseEntity<Void> deleteSubscription(@RequestBody @Valid SubscriptionRequestDTO dto) {
        subscriptionService.deleteSubscription(dto);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/subscription")
    public ResponseEntity<List<SubscriptionResponseDTO>> getAllSubscription(){
        return ResponseEntity.ok(subscriptionService.getAllSubscription().stream().map(SubscriptionResponseDTO::fromEntityToDto).toList());
    }

    @GetMapping("/subscription/user/{id}")
    public ResponseEntity<List<SubscriptionResponseDTO>> getSubscriptionByUser(@PathVariable Long id) {
        var subscriptions = subscriptionService.getByUser(id);
        return ResponseEntity.ok(subscriptions.stream().map(SubscriptionResponseDTO::fromEntityToDto).toList());
    }

    @GetMapping("/subscription/session/{id}")
    public ResponseEntity<List<SubscriptionResponseDTO>> getSubscriptionBySession(@PathVariable Long id) {
        var subscriptions = subscriptionService.getBySession(id);
        return ResponseEntity.ok(subscriptions.stream().map(SubscriptionResponseDTO::fromEntityToDto).toList());
    }
}
