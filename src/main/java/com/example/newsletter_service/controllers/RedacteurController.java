package com.example.newsletter_service.controllers;


import com.example.newsletter_service.dto.RedacteurRegistrationRequest;
import com.example.newsletter_service.dto.RedacteurResponse;
import com.example.newsletter_service.services.RedacteurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/redacteurs")
@RequiredArgsConstructor
public class RedacteurController {
    
    private final RedacteurService redacteurService;
    
    /**
     * POST /api/redacteurs/register
     * Inscription d'un nouveau rédacteur (ADMIN uniquement)
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<RedacteurResponse> registerRedacteur(
            @Valid @RequestBody RedacteurRegistrationRequest request) {
        return redacteurService.registerRedacteur(request);
    }
    
    /**
     * GET /api/redacteurs
     * Liste tous les rédacteurs (ADMIN uniquement)
     */
    @GetMapping
   
    public Flux<RedacteurResponse> getAllRedacteurs() {
        return redacteurService.getAllRedacteurs();
    }
    
    /**
     * GET /api/redacteurs/{id}
     * Récupère un rédacteur par son ID
     */
    @GetMapping("/{id}")
    public Mono<RedacteurResponse> getRedacteurById(@PathVariable UUID id) {
        return redacteurService.getRedacteurById(id);
    }
    
   
    
    
    
}
