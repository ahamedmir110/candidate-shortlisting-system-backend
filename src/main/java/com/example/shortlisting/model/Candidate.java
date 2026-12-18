package com.example.shortlisting.model;

import com.example.shortlisting.model.enums.CandidateStatus;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "candidates")
public class Candidate {
    @Id private String id;
    private String name;
    @Indexed(unique = true) private String email;
    private String phone;
    private String position;
    private String skills;
    private CandidateStatus status;
    private List<History> history = new ArrayList<>();
    private Instant createdAt;
    private Instant updatedAt;
    @Version private Long version;

    public record History(CandidateStatus status, String changedBy, Instant changedAt) {}
}
