package com.example.shortlisting.service;

import com.example.shortlisting.dto.candidate.CreateCandidateDto;
import com.example.shortlisting.exception.BadRequestException;
import com.example.shortlisting.exception.ResourceNotFoundException;
import com.example.shortlisting.model.Candidate;
import com.example.shortlisting.model.enums.CandidateStatus;
import com.example.shortlisting.repository.CandidateRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class CandidateService {
    private final CandidateRepository candidates;

    public CandidateService(CandidateRepository candidates) {
        this.candidates = candidates;
    }

    public List<Candidate> findAll() {
        return candidates.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    public Candidate findById(String id) {
        return candidates.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found"));
    }

    public Candidate create(CreateCandidateDto dto, String actor) {
        String email = dto.email().trim().toLowerCase();
        if (candidates.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("Candidate email already exists");
        }
        Candidate c = new Candidate();
        c.setName(dto.name().trim());
        c.setEmail(email);
        c.setPhone(dto.phone());
        c.setPosition(dto.position().trim());
        c.setSkills(dto.skills());
        c.setCreatedAt(Instant.now());
        return move(c, CandidateStatus.APPLIED, actor);
    }

    public Candidate updateStatus(String id, CandidateStatus next, String actor) {
        Candidate c = findById(id);
        if (!c.getStatus().canMoveTo(next)) {
            throw new BadRequestException("Invalid transition: " + c.getStatus() + " -> " + next);
        }
        return move(c, next, actor);
    }

    private Candidate move(Candidate c, CandidateStatus status, String actor) {
        c.setStatus(status);
        c.setUpdatedAt(Instant.now());
        c.getHistory().add(new Candidate.History(status, actor, c.getUpdatedAt()));
        return candidates.save(c);
    }
}
