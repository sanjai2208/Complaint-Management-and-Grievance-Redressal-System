package com.project.cms.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AuthResponse {

    @Schema(example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String accessToken;

    @Schema(example = "Bearer")
    private String tokenType = "Bearer";

    @Schema(example = "86400")
    private long expiresInSeconds;

    private UserDto user;
}
