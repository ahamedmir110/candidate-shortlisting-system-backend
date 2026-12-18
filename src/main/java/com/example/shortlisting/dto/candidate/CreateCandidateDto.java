package com.example.shortlisting.dto.candidate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateCandidateDto(
        @NotBlank String name,
        @NotBlank @Email String email,
        String phone,
        @NotBlank String position,
        String skills) {}
