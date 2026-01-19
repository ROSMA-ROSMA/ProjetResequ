package com.example.newsletter_service.repositories;
import com.example.newsletter_service.models.RedacteurRequest;
import com.example.newsletter_service.enums.RedacteurStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface RedacteurRequestRepository extends  R2dbcRepository<RedacteurRequest, UUID> {
    
    Mono<Boolean> existsByEmail(String email);
    
    Flux<RedacteurRequest> findByStatus(RedacteurStatus status);
    
    @Query("SELECT * FROM redacteur_requests WHERE status = :status ORDER BY created_at DESC") 
    Flux<RedacteurRequest> findByStatusOrderByCreatedAtDesc(RedacteurStatus status);
    
    Flux<RedacteurRequest> findByStatusOrderByCreatedAtDesc(RedacteurStatus status, Pageable pageable);
    
    @Query("SELECT COUNT(*) FROM redacteur_requests WHERE status = :status")
    Mono<Long> countByStatus(RedacteurStatus status);
}