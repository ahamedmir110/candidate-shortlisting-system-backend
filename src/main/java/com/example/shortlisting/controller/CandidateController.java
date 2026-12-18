package com.example.shortlisting.controller;

import com.example.shortlisting.dto.candidate.CreateCandidateDto;
import com.example.shortlisting.dto.candidate.UpdateStatusDto;
import com.example.shortlisting.dto.common.ApiResponse;
import com.example.shortlisting.model.Candidate;
import com.example.shortlisting.security.UserPrincipal;
import com.example.shortlisting.service.CandidateService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/candidates")
@PreAuthorize("hasAnyRole('RECRUITER','HR')")
public class CandidateController {
    private final CandidateService service;

    public CandidateController(CandidateService service) {
        this.service = service;
    }

    @GetMapping
    public ApiResponse<List<Candidate>> list() {
        return ApiResponse.success("Candidates fetched", service.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<Candidate> get(@PathVariable String id) {
        return ApiResponse.success("Candidate fetched", service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('RECRUITER')")
    public ApiResponse<Candidate> create(@Valid @RequestBody CreateCandidateDto dto,
                                         @AuthenticationPrincipal UserPrincipal me) {
        return ApiResponse.success("Candidate added", service.create(dto, me.getUsername()));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('RECRUITER')")
    public ApiResponse<Candidate> status(@PathVariable String id, @Valid @RequestBody UpdateStatusDto dto,
                                         @AuthenticationPrincipal UserPrincipal me) {
        return ApiResponse.success("Status updated", service.updateStatus(id, dto.status(), me.getUsername()));
    }
}
