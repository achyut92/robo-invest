package com.robo_invest.app.model;

import com.robo_invest.app.enums.PlanType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Builder;
import lombok.Getter;

import java.util.Set;

@Entity
@Getter
@Builder
public class DepositPlan {
    Customer customer;
    PlanType type;
    @OneToMany(mappedBy = "depositPlan")
    Set<DepositPlanAllocation> allocations;

}
