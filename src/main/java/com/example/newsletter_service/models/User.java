package com.example.newsletter_service.models;

import com.example.newsletter_service.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public  abstract class User {
    @Id
    private UUID id;
    
    
    private String email;
    
    
    private String password;
    
    
    private Role role;
    

    private LocalDateTime createdAt;
    
    
    private LocalDateTime updatedAt;
}