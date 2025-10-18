package com.robo_invest.app.repository;

import com.robo_invest.app.model.Customer;
import com.robo_invest.app.model.DepositPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DepositPlanRepository extends JpaRepository<DepositPlan, Long> {
    List<DepositPlan> findByCustomer(Customer customer);
}
