package com.robo_invest.app.model;

import com.robo_invest.app.enums.PlanType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Builder;
import lombok.Getter;

import java.util.Set;

@Entity
@Getter
@Builder
public class DepositPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    Customer customer;
    PlanType type;
    @OneToMany(mappedBy = "depositPlan")
    Set<DepositPlanAllocation> allocations;

}
