package com.reffersync.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "rewards")
public class Reward {

    @Id
    private String id;

    private String employeeId;       // User.id

    private String employeeName;

    private String referralId;       // Referral.id that triggered the reward

    private String candidateName;

    private RewardType type;

    private Double amount;           // INR value

    private String description;

    @Builder.Default
    private boolean paid = false;

    @Builder.Default
    private LocalDateTime earnedAt = LocalDateTime.now();

    private LocalDateTime paidAt;

    public enum RewardType {
        REFERRAL_SUBMITTED,    // Small reward just for submitting
        CANDIDATE_HIRED        // Big reward when candidate is hired
    }
}
