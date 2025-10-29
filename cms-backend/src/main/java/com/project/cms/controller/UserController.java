package com.project.cms.controller;

import com.project.cms.user.UserRepo;
import com.project.cms.user.UserService;
import com.project.cms.user.dto.UserDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Users")
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepo repo;
    private final UserService userService;

    public UserController(UserRepo repo, UserService userService) {
        this.repo = repo;
        this.userService = userService;
    }

    @Operation(summary = "Get current authenticated user")
    @GetMapping("/me")
    public ResponseEntity<UserDto> me(@AuthenticationPrincipal UserDetails principal) {
        var user = repo.findByEmail(principal.getUsername()).orElseThrow();
        return ResponseEntity.ok(userService.toDto(user));
    }
}
