package com.project.cms.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data

public class RegisterRequest {
    @Schema(example = "sanjai@example.com")
    @NotBlank @Email
    private String email;

    @Schema(example = "sanjai Boopathi")
    @NotBlank
    @Size(min = 3,max = 100)
    private String fullName;

    @Schema(example = "sanjai1234")
    @NotBlank
    @Size(min = 6, max = 70)
    private String password;


}
