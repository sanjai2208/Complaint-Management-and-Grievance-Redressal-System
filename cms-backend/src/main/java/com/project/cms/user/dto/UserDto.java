package com.project.cms.user.dto;

import com.project.cms.model.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDto {
    @Schema(format = "uuid")
    private UUID id;
    private String email;
    private String fullName;
    private Set<Role> roles;
    private Instant createdAt;
}
