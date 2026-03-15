package com.reffersync.service;

import com.reffersync.dto.Dto;
import com.reffersync.model.Reward;
import com.reffersync.model.User;
import com.reffersync.repository.RewardRepository;
import com.reffersync.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RewardService {

    @Autowired private RewardRepository rewardRepository;
    @Autowired private UserRepository userRepository;

    public Dto.RewardSummaryResponse getMyRewards() {
        User currentUser = getCurrentUser();
        List<Reward> rewards = rewardRepository.findByEmployeeId(currentUser.getId());

        double totalEarned = rewards.stream()
                .mapToDouble(r -> r.getAmount() != null ? r.getAmount() : 0).sum();

        double totalPending = rewards.stream()
                .filter(r -> !r.isPaid())
                .mapToDouble(r -> r.getAmount() != null ? r.getAmount() : 0).sum();

        return Dto.RewardSummaryResponse.builder()
                .totalEarned(totalEarned)
                .totalPending(totalPending)
                .totalRewards(rewards.size())
                .rewards(rewards.stream().map(this::toResponse).collect(Collectors.toList()))
                .build();
    }

    // Admin: mark reward as paid
    public Dto.MessageResponse markAsPaid(String rewardId) {
        Reward reward = rewardRepository.findById(rewardId)
                .orElseThrow(() -> new RuntimeException("Reward not found: " + rewardId));
        reward.setPaid(true);
        reward.setPaidAt(java.time.LocalDateTime.now());
        rewardRepository.save(reward);
        return Dto.MessageResponse.builder()
                .success(true)
                .message("Reward marked as paid for " + reward.getEmployeeName())
                .build();
    }

    // Admin: get all rewards
    public List<Dto.RewardResponse> getAllRewards() {
        return rewardRepository.findAll().stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private Dto.RewardResponse toResponse(Reward r) {
        return Dto.RewardResponse.builder()
                .id(r.getId())
                .candidateName(r.getCandidateName())
                .type(r.getType())
                .amount(r.getAmount())
                .description(r.getDescription())
                .paid(r.isPaid())
                .earnedAt(r.getEarnedAt())
                .build();
    }
}
