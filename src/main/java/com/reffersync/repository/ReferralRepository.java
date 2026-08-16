package com.reffersync.repository;

import com.reffersync.model.Referral;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReferralRepository extends MongoRepository<Referral, String> {

    // All referrals by a specific employee
    List<Referral> findByReferredById(String referredById);

    // Duplicate detection — find existing referral by candidate email
    Optional<Referral> findFirstByCandidateEmailIgnoreCaseAndIsDuplicateFalse(String candidateEmail);

    // Duplicate detection — find existing referral by candidate phone
    Optional<Referral> findFirstByCandidatePhoneAndIsDuplicateFalse(String candidatePhone);

    // All non-duplicate referrals for a candidate email
    List<Referral> findByCandidateEmailIgnoreCase(String candidateEmail);

    // Filter by status
    List<Referral> findByStatus(Referral.Status status);

    // Count by status for dashboard stats
    long countByStatus(Referral.Status status);

    // Count by referredById for employee stats
    long countByReferredById(String referredById);

    long countByReferredByIdAndStatus(String referredById, Referral.Status status);

    long countByReferredByIdAndIsDuplicate(String referredById, boolean isDuplicate);

    // Count all duplicate referrals
    long countByIsDuplicate(boolean isDuplicate);

    // Count referrals where reward was granted
    long countByRewardGranted(boolean rewardGranted);
}
