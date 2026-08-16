package com.reffersync;

import com.reffersync.dto.Dto;
import com.reffersync.model.User;
import com.reffersync.repository.ReferralRepository;
import com.reffersync.repository.UserRepository;
import com.reffersync.service.ReferralService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest
public class ReferralBenchmarkTest {

    @Autowired
    private ReferralService referralService;

    @Autowired
    private ReferralRepository referralRepository;

    @Autowired
    private UserRepository userRepository;


    @BeforeEach
    void setup() {

        // Clean old referrals so benchmark starts fresh
        referralRepository.deleteAll();

        // Authenticate as the seeded employee
        User user = userRepository
                .findByEmail("alex@reffersync.com")
                .orElseThrow(() ->
                        new RuntimeException("Benchmark user not found"));

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        user.getEmail(),
                        null,
                        new ArrayList<>()
                );

        SecurityContextHolder
                .getContext()
                .setAuthentication(authentication);
    }


    @Test
    void benchmarkDuplicateDetection() {

        int totalRequests = 0;
        int expectedDuplicates = 0;
        int detectedDuplicates = 0;

        List<Long> responseTimes = new ArrayList<>();


        // =====================================================
        // 1. CREATE 150 UNIQUE REFERRALS
        // =====================================================

        for (int i = 1; i <= 150; i++) {

            Dto.ReferralRequest request = createRequest(
                    "Candidate " + i,
                    "candidate" + i + "@test.com",
                    "900000" + String.format("%04d", i)
            );

            long startTime = System.nanoTime();

            Dto.ReferralResponse response =
                    referralService.submitReferral(request);

            long endTime = System.nanoTime();

            responseTimes.add((endTime - startTime) / 1_000_000);

            totalRequests++;

            if (response.isDuplicate()) {
                detectedDuplicates++;
            }
        }


        // =====================================================
        // 2. CREATE 25 EMAIL DUPLICATES
        // =====================================================

        for (int i = 1; i <= 25; i++) {

            Dto.ReferralRequest request = createRequest(
                    "Email Duplicate " + i,
                    "candidate" + i + "@test.com",
                    "800000" + String.format("%04d", i)
            );

            long startTime = System.nanoTime();

            Dto.ReferralResponse response =
                    referralService.submitReferral(request);

            long endTime = System.nanoTime();

            responseTimes.add((endTime - startTime) / 1_000_000);

            totalRequests++;
            expectedDuplicates++;

            if (response.isDuplicate()) {
                detectedDuplicates++;
            }
        }


        // =====================================================
        // 3. CREATE 15 PHONE DUPLICATES
        // =====================================================

        for (int i = 26; i <= 40; i++) {

            Dto.ReferralRequest request = createRequest(
                    "Phone Duplicate " + i,
                    "phoneunique" + i + "@test.com",
                    "900000" + String.format("%04d", i)
            );

            long startTime = System.nanoTime();

            Dto.ReferralResponse response =
                    referralService.submitReferral(request);

            long endTime = System.nanoTime();

            responseTimes.add((endTime - startTime) / 1_000_000);

            totalRequests++;
            expectedDuplicates++;

            if (response.isDuplicate()) {
                detectedDuplicates++;
            }
        }


        // =====================================================
        // 4. CREATE 10 EXACT DUPLICATES
        // =====================================================

        for (int i = 41; i <= 50; i++) {

            Dto.ReferralRequest request = createRequest(
                    "Exact Duplicate " + i,
                    "candidate" + i + "@test.com",
                    "900000" + String.format("%04d", i)
            );

            long startTime = System.nanoTime();

            Dto.ReferralResponse response =
                    referralService.submitReferral(request);

            long endTime = System.nanoTime();

            responseTimes.add((endTime - startTime) / 1_000_000);

            totalRequests++;
            expectedDuplicates++;

            if (response.isDuplicate()) {
                detectedDuplicates++;
            }
        }


        // =====================================================
        // CALCULATE RESULTS
        // =====================================================

        double averageResponseTime = responseTimes
                .stream()
                .mapToLong(Long::longValue)
                .average()
                .orElse(0.0);

        long minResponseTime = responseTimes
                .stream()
                .mapToLong(Long::longValue)
                .min()
                .orElse(0);

        long maxResponseTime = responseTimes
                .stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(0);


        double detectionAccuracy = expectedDuplicates > 0
                ? (detectedDuplicates * 100.0) / expectedDuplicates
                : 0.0;


        // =====================================================
        // PRINT BENCHMARK RESULTS
        // =====================================================

        System.out.println("\n==========================================");
        System.out.println("     REFFERSYNC BENCHMARK RESULTS");
        System.out.println("==========================================");

        System.out.println("Total Requests: " + totalRequests);

        System.out.println("Expected Duplicates: " + expectedDuplicates);

        System.out.println("Detected Duplicates: " + detectedDuplicates);

        System.out.printf(
                "Duplicate Detection Accuracy: %.2f%%%n",
                detectionAccuracy
        );

        System.out.printf(
                "Average Processing Time: %.2f ms%n",
                averageResponseTime
        );

        System.out.println(
                "Minimum Processing Time: " + minResponseTime + " ms"
        );

        System.out.println(
                "Maximum Processing Time: " + maxResponseTime + " ms"
        );

        System.out.println("==========================================\n");
    }


    // Helper method to create referral requests
    private Dto.ReferralRequest createRequest(
            String name,
            String email,
            String phone
    ) {

        Dto.ReferralRequest request =
                new Dto.ReferralRequest();

        request.setCandidateName(name);

        request.setCandidateEmail(email);

        request.setCandidatePhone(phone);

        request.setCandidateLinkedIn(
                "linkedin.com/in/" +
                        name.toLowerCase().replace(" ", "-")
        );

        request.setRoleApplied("Software Engineer");

        request.setExperienceLevel("1-3 years");

        request.setReferralNote(
                "Benchmark referral generated for duplicate detection testing."
        );

        return request;
    }
}