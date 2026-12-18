package com.example.shortlisting.controller;

import com.example.shortlisting.dto.common.ApiResponse;
import com.example.shortlisting.dto.user.UserResponseDto;
import com.example.shortlisting.mapper.DtoMapper;
import com.example.shortlisting.security.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {
    @GetMapping("/api/users/me")
    public ApiResponse<UserResponseDto> me(@AuthenticationPrincipal UserPrincipal me) {
        return ApiResponse.success("Profile fetched", DtoMapper.user(me.getUser()));
    }
}
