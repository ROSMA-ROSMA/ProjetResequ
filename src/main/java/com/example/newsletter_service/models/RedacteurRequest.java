package com.example.newsletter_service.models;
import com.example.newsletter_service.enums.RedacteurStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Table("redacteur_requests")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RedacteurRequest {
    
    @Id
    private UUID id;
    
    private String email;
    
    private String password;
    
    private String nom;
    
    private String prenom;
    
    @Builder.Default
    private RedacteurStatus status = RedacteurStatus.PENDING;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime processedAt;
    
    private UUID processedBy; // ID de l'admin qui a traité la demande
    
    private String rejectionReason;


}
