package com.example.newsletter_service.repositories;

import com.example.newsletter_service.models.Redacteur;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface RedacteurRepository extends R2dbcRepository<Redacteur, UUID> {
    Mono<Redacteur> findByEmail(String email);
    Mono<Boolean> existsByEmail(String email);
}