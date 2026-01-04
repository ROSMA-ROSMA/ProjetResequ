package com.example.newsletter_service.repositories;




import com.example.newsletter_service.models.ConsumerGroup;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ConsumerGroupRepository extends R2dbcRepository<ConsumerGroup, Long> {

    Mono<ConsumerGroup> findByGroupId(String groupId);

    Flux<ConsumerGroup> findByStatus(String status);

    Mono<ConsumerGroup> findByCategorySignature(String categorySignature);
}