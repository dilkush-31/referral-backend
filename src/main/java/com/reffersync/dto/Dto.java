package com.reffersync.dto;

import com.reffersync.model.Referral;
import com.reffersync.model.Reward;
import com.reffersync.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
         //basically pojo
public class Dto {

    // ── AUTH ──────────────────────────────────────────────

    @Data
    public static class RegisterRequest {
        @NotBlank private String name;
        @Email @NotBlank private String email;
        @NotBlank @Size(min = 6) private String password;
        private String department;
        private String employeeId;
        private User.Role role;  // defaults to EMPLOYEE if null
    }

    @Data
    public static class LoginRequest {
        @Email @NotBlank private String email;
        @NotBlank private String password;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AuthResponse {
        private String token;
        private String id;
        private String name;
        private String email;
        private String role;
        private String department;
    }

    // ── REFERRAL ──────────────────────────────────────────

    @Data
    public static class ReferralRequest {
        @NotBlank private String candidateName;
        @Email @NotBlank private String candidateEmail;
        private String candidatePhone;
        private String candidateLinkedIn;
        @NotBlank private String roleApplied;
        private String experienceLevel;
        private String referralNote;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ReferralResponse {
        private String id;
        private String candidateName;
        private String candidateEmail;
        private String candidatePhone;
        private String candidateLinkedIn;
        private String roleApplied;
        private String experienceLevel;
        private String referralNote;
        private String referredByName;
        private Referral.Status status;
        private boolean isDuplicate;
        private String duplicateReason;
        private LocalDateTime createdAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DuplicateCheckResponse {
        private boolean isDuplicate;
        private String message;
        private String originalReferrerName;
        private LocalDateTime originalReferralDate;
    }

    @Data
    public static class StatusUpdateRequest {
        private Referral.Status status;
    }

    // ── STATS ─────────────────────────────────────────────

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class EmployeeStatsResponse {
        private long totalReferrals;
        private long approved;
        private long hired;
        private long duplicates;
        private double totalRewardsEarned;
        private List<ReferralResponse> referrals;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AdminStatsResponse {
        private long totalReferrals;
        private long underReview;
        private long approved;
        private long hired;
        private long rejected;
        private long duplicates;

        // Analytics metrics
        private long validReferrals;
        private long rewardsGranted;

        private double duplicateRate;
        private double validReferralRate;
        private double hiringRate;


        private List<ReferralResponse> referrals;
    }

    // ── REWARD ────────────────────────────────────────────

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class RewardResponse {
        private String id;
        private String candidateName;
        private Reward.RewardType type;
        private Double amount;
        private String description;
        private boolean paid;
        private LocalDateTime earnedAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class RewardSummaryResponse {
        private double totalEarned;
        private double totalPending;
        private long totalRewards;
        private List<RewardResponse> rewards;
    }

    // ── GENERIC ───────────────────────────────────────────

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class MessageResponse {
        private String message;
        private boolean success;
    }
}
