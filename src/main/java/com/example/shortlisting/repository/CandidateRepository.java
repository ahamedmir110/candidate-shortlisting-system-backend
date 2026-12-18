package com.example.shortlisting.repository;

import com.example.shortlisting.model.Candidate;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CandidateRepository extends MongoRepository<Candidate, String> {
    boolean existsByEmailIgnoreCase(String email);
}
