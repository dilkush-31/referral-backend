package com.reffersync.controller;

import com.reffersync.dto.Dto;
import com.reffersync.model.Referral;
import com.reffersync.service.ReferralService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/referrals")
public class ReferralController {

    @Autowired
    private ReferralService referralService;

    /**
     * POST /api/referrals/submit
     * Employee submits a new referral.
     * Duplicate detection runs automatically inside the service.
     */
    @PostMapping("/submit")
    @PreAuthorize("hasRole('EMPLOYEE') or hasRole('ADMIN')")
    public ResponseEntity<?> submitReferral(@Valid @RequestBody Dto.ReferralRequest request) {
        try {
            Dto.ReferralResponse response = referralService.submitReferral(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    Dto.MessageResponse.builder().success(false).message(e.getMessage()).build());
        }
    }

    /**
     * GET /api/referrals/check-duplicate?email=xxx&phone=yyy
     * Live duplicate check before form submission.
     */
    @GetMapping("/check-duplicate")
    @PreAuthorize("hasRole('EMPLOYEE') or hasRole('ADMIN')")
    public ResponseEntity<Dto.DuplicateCheckResponse> checkDuplicate(
            @RequestParam String email,
            @RequestParam(required = false) String phone) {
        return ResponseEntity.ok(referralService.checkDuplicate(email, phone));
    }

    /**
     * GET /api/referrals/my
     * Employee gets their own referrals + stats.
     */
    @GetMapping("/my")
    @PreAuthorize("hasRole('EMPLOYEE') or hasRole('ADMIN')")
    public ResponseEntity<Dto.EmployeeStatsResponse> getMyReferrals() {
        return ResponseEntity.ok(referralService.getMyReferrals());
    }

    /**
     * GET /api/referrals/all?status=UNDER_REVIEW
     * Admin gets all referrals with optional status filter.
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Dto.AdminStatsResponse> getAllReferrals(
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(referralService.getAllReferrals(status));
    }

    /**
     * PATCH /api/referrals/{id}/status
     * Admin updates referral status (triggers hiring reward automatically).
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateStatus(
            @PathVariable String id,
            @RequestBody Dto.StatusUpdateRequest request) {
        try {
            Dto.ReferralResponse response = referralService.updateStatus(id, request.getStatus());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    Dto.MessageResponse.builder().success(false).message(e.getMessage()).build());
        }
    }
}
