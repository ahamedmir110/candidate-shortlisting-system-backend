package com.example.shortlisting.model.enums;

/** Fixed flow: APPLIED -> SHORTLISTED -> REJECTED. No skipping, going back, or changing REJECTED. */
public enum CandidateStatus {
    APPLIED, SHORTLISTED, REJECTED;

    public boolean canMoveTo(CandidateStatus next) {
        return next != null && next.ordinal() == ordinal() + 1;
    }
}
