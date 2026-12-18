package com.example.shortlisting.dto.candidate;

import com.example.shortlisting.model.enums.CandidateStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusDto(@NotNull CandidateStatus status) {}
