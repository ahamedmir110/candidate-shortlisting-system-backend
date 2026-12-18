package com.example.shortlisting.dto.user;

import com.example.shortlisting.model.enums.Role;

public record UserResponseDto(String id, String name, String email, Role role) {}
