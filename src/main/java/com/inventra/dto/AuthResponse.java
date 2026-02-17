package com.inventra.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {
    
    private String token;
    
    @Builder.Default  // ✅ ADD THIS
    private String tokenType = "Bearer";
    
    private String username;
    private String email;
    private String role;
    private String message;
    
    public AuthResponse(String message) {
        this.message = message;
    }
}