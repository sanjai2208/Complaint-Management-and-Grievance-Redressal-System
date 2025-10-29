package com.project.cms.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest {

    @Schema(example = "sanjai@example.com")
    @NotBlank
    @Email
    private String email;


    @Schema(example = "sanjai1234")
    @NotBlank
    @Size(min = 6, max = 70)
    private String password;

}
