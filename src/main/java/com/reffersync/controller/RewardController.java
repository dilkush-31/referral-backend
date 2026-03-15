package com.reffersync.controller;

import com.reffersync.dto.Dto;
import com.reffersync.service.RewardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rewards")
public class RewardController {

    @Autowired
    private RewardService rewardService;

    /**
     * GET /api/rewards/my
     * Employee views their own reward summary + history.
     */
    @GetMapping("/my")
    @PreAuthorize("hasRole('EMPLOYEE') or hasRole('ADMIN')")
    public ResponseEntity<Dto.RewardSummaryResponse> getMyRewards() {
        return ResponseEntity.ok(rewardService.getMyRewards());
    }

    /**
     * GET /api/rewards/all
     * Admin views all rewards across all employees.
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Dto.RewardResponse>> getAllRewards() {
        return ResponseEntity.ok(rewardService.getAllRewards());
    }

    /**
     * PATCH /api/rewards/{id}/mark-paid
     * Admin marks a reward as paid.
     */
    @PatchMapping("/{id}/mark-paid")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Dto.MessageResponse> markAsPaid(@PathVariable String id) {
        try {
            return ResponseEntity.ok(rewardService.markAsPaid(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    Dto.MessageResponse.builder().success(false).message(e.getMessage()).build());
        }
    }
}
