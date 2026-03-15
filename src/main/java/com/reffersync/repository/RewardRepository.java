package com.reffersync.repository;

import com.reffersync.model.Reward;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RewardRepository extends MongoRepository<Reward, String> {

    List<Reward> findByEmployeeId(String employeeId);

    List<Reward> findByEmployeeIdAndPaid(String employeeId, boolean paid);

    // Total earned by an employee (sum computed in service layer)
    List<Reward> findByEmployeeIdAndPaidFalse(String employeeId);

    long countByEmployeeId(String employeeId);
}
