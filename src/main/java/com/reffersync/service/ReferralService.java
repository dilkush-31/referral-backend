package com.reffersync.service;

import com.reffersync.dto.Dto;
import com.reffersync.model.Referral;
import com.reffersync.model.Reward;
import com.reffersync.model.User;
import com.reffersync.repository.ReferralRepository;
import com.reffersync.repository.RewardRepository;
import com.reffersync.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ReferralService {

    @Autowired private ReferralRepository referralRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private RewardRepository rewardRepository;

    // ── SUBMIT REFERRAL ───────────────────────────────────────────────────────

    public Dto.ReferralResponse submitReferral(Dto.ReferralRequest request) {
        User currentUser = getCurrentUser();

        // ── DUPLICATE DETECTION LOGIC ─────────────────────────────────────────
        // Check by email first (primary key), then phone (secondary key)
        Optional<Referral> existingByEmail = referralRepository
                .findFirstByCandidateEmailIgnoreCaseAndIsDuplicateFalse(request.getCandidateEmail());

        Optional<Referral> existingByPhone = (request.getCandidatePhone() != null && !request.getCandidatePhone().isBlank())
                ? referralRepository.findFirstByCandidatePhoneAndIsDuplicateFalse(request.getCandidatePhone())
                : Optional.empty();

        boolean isDuplicate = existingByEmail.isPresent() || existingByPhone.isPresent();
        Referral originalReferral = existingByEmail.orElse(existingByPhone.orElse(null));

        String duplicateReason = null;
        if (isDuplicate && originalReferral != null) {
            String matchedField = existingByEmail.isPresent() ? "email" : "phone number";
            duplicateReason = String.format(
                    "Candidate with same %s was already referred by %s on %s",
                    matchedField,
                    originalReferral.getReferredByName(),
                    originalReferral.getCreatedAt().toLocalDate()
            );
        }

        // Build and save referral
        Referral referral = Referral.builder()
                .candidateName(request.getCandidateName())
                .candidateEmail(request.getCandidateEmail().toLowerCase())
                .candidatePhone(request.getCandidatePhone())
                .candidateLinkedIn(request.getCandidateLinkedIn())
                .roleApplied(request.getRoleApplied())
                .experienceLevel(request.getExperienceLevel())
                .referralNote(request.getReferralNote())
                .referredById(currentUser.getId())
                .referredByName(currentUser.getName())
                .isDuplicate(isDuplicate)
                .status(isDuplicate ? Referral.Status.DUPLICATE : Referral.Status.UNDER_REVIEW)
                .duplicateOfReferralId(originalReferral != null ? originalReferral.getId() : null)
                .duplicateReason(duplicateReason)
                .build();

        referralRepository.save(referral);

        // Grant small reward for valid (non-duplicate) submission
        if (!isDuplicate) {
            grantReward(currentUser, referral, Reward.RewardType.REFERRAL_SUBMITTED, 500.0,
                    "Reward for referring " + request.getCandidateName());
        }

        return toResponse(referral);
    }

    // ── CHECK DUPLICATE BEFORE SUBMIT (live check from frontend) ─────────────

    public Dto.DuplicateCheckResponse checkDuplicate(String email, String phone) {
        Optional<Referral> byEmail = referralRepository
                .findFirstByCandidateEmailIgnoreCaseAndIsDuplicateFalse(email);

        if (byEmail.isPresent()) {
            Referral original = byEmail.get();
            return Dto.DuplicateCheckResponse.builder()
                    .isDuplicate(true)
                    .message("This candidate's email was already referred by " + original.getReferredByName())
                    .originalReferrerName(original.getReferredByName())
                    .originalReferralDate(original.getCreatedAt())
                    .build();
        }

        if (phone != null && !phone.isBlank()) {
            Optional<Referral> byPhone = referralRepository
                    .findFirstByCandidatePhoneAndIsDuplicateFalse(phone);
            if (byPhone.isPresent()) {
                Referral original = byPhone.get();
                return Dto.DuplicateCheckResponse.builder()
                        .isDuplicate(true)
                        .message("This candidate's phone was already referred by " + original.getReferredByName())
                        .originalReferrerName(original.getReferredByName())
                        .originalReferralDate(original.getCreatedAt())
                        .build();
            }
        }

        return Dto.DuplicateCheckResponse.builder()
                .isDuplicate(false)
                .message("No duplicate found. Safe to submit.")
                .build();
    }

    // ── GET MY REFERRALS (Employee) ───────────────────────────────────────────

    public Dto.EmployeeStatsResponse getMyReferrals() {
        User currentUser = getCurrentUser();
        List<Referral> referrals = referralRepository.findByReferredById(currentUser.getId());

        double totalRewards = rewardRepository.findByEmployeeId(currentUser.getId())
                .stream().mapToDouble(r -> r.getAmount() != null ? r.getAmount() : 0).sum();

        return Dto.EmployeeStatsResponse.builder()
                .totalReferrals(referrals.size())
                .approved(referrals.stream().filter(r -> r.getStatus() == Referral.Status.APPROVED).count())
                .hired(referrals.stream().filter(r -> r.getStatus() == Referral.Status.HIRED).count())
                .duplicates(referrals.stream().filter(Referral::isDuplicate).count())
                .totalRewardsEarned(totalRewards)
                .referrals(referrals.stream().map(this::toResponse).collect(Collectors.toList()))
                .build();
    }

    // ── GET ALL REFERRALS (Admin) ─────────────────────────────────────────────

    public Dto.AdminStatsResponse getAllReferrals(String statusFilter) {

        List<Referral> referrals;

        if (statusFilter != null && !statusFilter.isBlank()) {
            try {
                Referral.Status status =
                        Referral.Status.valueOf(statusFilter.toUpperCase());

                referrals = referralRepository.findByStatus(status);

            } catch (IllegalArgumentException e) {
                referrals = referralRepository.findAll();
            }

        } else {
            referrals = referralRepository.findAll();
        }

        // ── ANALYTICS CALCULATIONS ─────────────────────────────

        long totalReferrals = referralRepository.count();

        long duplicates = referralRepository.countByIsDuplicate(true);

        long validReferrals = referralRepository.countByIsDuplicate(false);

        long rewardsGranted = referralRepository.countByRewardGranted(true);

        long hired = referralRepository.countByStatus(Referral.Status.HIRED);


        // ── PERCENTAGE CALCULATIONS ────────────────────────────

        double duplicateRate = totalReferrals > 0
                ? (duplicates * 100.0) / totalReferrals
                : 0.0;

        double validReferralRate = totalReferrals > 0
                ? (validReferrals * 100.0) / totalReferrals
                : 0.0;

        double hiringRate = validReferrals > 0
                ? (hired * 100.0) / validReferrals
                : 0.0;


        // ── BUILD RESPONSE ─────────────────────────────────────

        return Dto.AdminStatsResponse.builder()
                .totalReferrals(totalReferrals)
                .underReview(
                        referralRepository.countByStatus(
                                Referral.Status.UNDER_REVIEW
                        )
                )
                .approved(
                        referralRepository.countByStatus(
                                Referral.Status.APPROVED
                        )
                )
                .hired(hired)
                .rejected(
                        referralRepository.countByStatus(
                                Referral.Status.REJECTED
                        )
                )
                .duplicates(duplicates)

                // New analytics fields
                .validReferrals(validReferrals)
                .rewardsGranted(rewardsGranted)
                .duplicateRate(duplicateRate)
                .validReferralRate(validReferralRate)
                .hiringRate(hiringRate)

                .referrals(
                        referrals.stream()
                                .map(this::toResponse)
                                .collect(Collectors.toList())
                )
                .build();
    }

    // ── UPDATE STATUS (Admin) ─────────────────────────────────────────────────

    public Dto.ReferralResponse updateStatus(String referralId, Referral.Status newStatus) {
        Referral referral = referralRepository.findById(referralId)
                .orElseThrow(() -> new RuntimeException("Referral not found: " + referralId));

        Referral.Status oldStatus = referral.getStatus();
        referral.setStatus(newStatus);
        referral.setUpdatedAt(LocalDateTime.now());
        referralRepository.save(referral);

        // Grant hiring reward when candidate is marked as HIRED
        if (newStatus == Referral.Status.HIRED && oldStatus != Referral.Status.HIRED
                && !referral.isDuplicate() && !referral.isRewardGranted()) {

            User referrer = userRepository.findById(referral.getReferredById()).orElse(null);
            if (referrer != null) {
                grantReward(referrer, referral, Reward.RewardType.CANDIDATE_HIRED, 5000.0,
                        referral.getCandidateName() + " was hired!");
                referral.setRewardGranted(true);
                referralRepository.save(referral);
            }
        }

        return toResponse(referral);
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────

    private void grantReward(User employee, Referral referral, Reward.RewardType type,
                              Double amount, String description) {
        Reward reward = Reward.builder()
                .employeeId(employee.getId())
                .employeeName(employee.getName())
                .referralId(referral.getId())
                .candidateName(referral.getCandidateName())
                .type(type)
                .amount(amount)
                .description(description)
                .build();
        rewardRepository.save(reward);
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }

    private Dto.ReferralResponse toResponse(Referral r) {
        return Dto.ReferralResponse.builder()
                .id(r.getId())
                .candidateName(r.getCandidateName())
                .candidateEmail(r.getCandidateEmail())
                .candidatePhone(r.getCandidatePhone())
                .candidateLinkedIn(r.getCandidateLinkedIn())
                .roleApplied(r.getRoleApplied())
                .experienceLevel(r.getExperienceLevel())
                .referralNote(r.getReferralNote())
                .referredByName(r.getReferredByName())
                .status(r.getStatus())
                .isDuplicate(r.isDuplicate())
                .duplicateReason(r.getDuplicateReason())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
