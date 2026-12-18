package com.example.shortlisting.mapper;

import com.example.shortlisting.dto.user.UserResponseDto;
import com.example.shortlisting.model.User;

public final class DtoMapper {
    private DtoMapper() {}

    public static UserResponseDto user(User u) {
        return new UserResponseDto(u.getId(), u.getName(), u.getEmail(), u.getRole());
    }
}
