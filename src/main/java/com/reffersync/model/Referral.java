package com.reffersync.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "referrals")
public class Referral {

    @Id
    private String id;

    // Candidate info
    private String candidateName;

    @Indexed
    private String candidateEmail;       // Primary duplicate-detection key

    private String candidatePhone;       // Secondary duplicate-detection key

    private String candidateLinkedIn;

    private String roleApplied;

    private String experienceLevel;

    private String referralNote;

    // Referrer info
    private String referredById;         // User.id of the employee

    private String referredByName;

    // Status
    @Builder.Default
    private Status status = Status.UNDER_REVIEW;

    // Duplicate tracking
    @Builder.Default
    private boolean isDuplicate = false;

    private String duplicateOfReferralId;  // Points to the first (original) referral id

    private String duplicateReason;        // e.g. "Same email as referral #XYZ by Meera Nair"

    // Reward
    @Builder.Default
    private boolean rewardGranted = false;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    public enum Status {
        UNDER_REVIEW, APPROVED, REJECTED, HIRED, DUPLICATE
    }
}
