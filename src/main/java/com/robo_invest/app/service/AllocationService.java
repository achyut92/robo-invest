package com.robo_invest.app.service;

import com.robo_invest.app.enums.PlanType;
import com.robo_invest.app.error.Exceptions.AccountNotFoundException;
import com.robo_invest.app.model.Customer;
import com.robo_invest.app.model.Deposit;
import com.robo_invest.app.model.DepositPlan;
import com.robo_invest.app.model.DepositPlanAllocation;
import com.robo_invest.app.repository.CustomerRepository;
import com.robo_invest.app.repository.DepositPlanRepository;
import com.robo_invest.app.repository.DepositRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.robo_invest.app.helper.AllocationHelper.applyPlanAllocation;
import static com.robo_invest.app.helper.AllocationHelper.distributeLeftover;

@Service
public class AllocationService {

    private final CustomerRepository customerRepository;
    private final DepositPlanRepository depositPlanRepository;
    private final DepositRepository depositRepository;

    public AllocationService(CustomerRepository customerRepository, DepositPlanRepository depositPlanRepository,
                             DepositRepository depositRepository) {
        this.customerRepository = customerRepository;
        this.depositPlanRepository = depositPlanRepository;
        this.depositRepository = depositRepository;
    }

    @Transactional
    public Map<Long, BigDecimal> allocate(Long customerId) {
        Optional<Customer> customerOpt = customerRepository.findById(customerId);
        if (customerOpt.isEmpty()) {
            throw new AccountNotFoundException();
        }
        Customer customer = customerOpt.get();
        List<Deposit> deposits = depositRepository.findByReferenceCode(customer.getReferenceCode());
        List<DepositPlan> depositPlans = depositPlanRepository.findByCustomer(customer);

        Map<Long, BigDecimal> allocationMap = handleAllocation(deposits, depositPlans);

        //To-Do: Update Customer Portfolio's net deposits

        return allocationMap.entrySet().stream()
                .collect(Collectors.toMap(e -> e.getKey(), Map.Entry::getValue));

    }

    private Map<Long, BigDecimal> handleAllocation(List<Deposit> deposits, List<DepositPlan> depositPlans) {

        BigDecimal totalDeposit = deposits.stream()
                .map(Deposit::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        //One-time Deposit plans
        List<DepositPlanAllocation> oneTimeAllocation = depositPlans.stream()
                .filter(plan -> plan.getType().equals(PlanType.ONE_TIME))
                .flatMap(plan -> plan.getAllocations().stream()
                        .filter(alloc -> alloc.getAmount().compareTo(BigDecimal.ZERO) > 0))
                .collect(Collectors.toList());

        //Monthly Deposit plans
        List<DepositPlanAllocation> monthlyAllocation = depositPlans.stream()
                .filter(plan -> plan.getType().equals(PlanType.MONTHLY))
                .flatMap(plan -> plan.getAllocations().stream()
                        .filter(alloc -> alloc.getAmount().compareTo(BigDecimal.ZERO) > 0))
                .collect(Collectors.toList());

        Map<Long, BigDecimal> allocationMap = new HashMap<>();

        //Allocation for One-time plans
        if (!oneTimeAllocation.isEmpty() && totalDeposit.compareTo(BigDecimal.ZERO)  > 0) {
            totalDeposit = applyPlanAllocation(oneTimeAllocation, totalDeposit, allocationMap);
        }

        //Allocation for Monthly plans
        if (!monthlyAllocation.isEmpty() && totalDeposit.compareTo(BigDecimal.ZERO) > 0) {
            totalDeposit = applyPlanAllocation(monthlyAllocation, totalDeposit, allocationMap);
        }

        //Proportionally distribute excess amount
        if (totalDeposit.compareTo(BigDecimal.ZERO) > 0 && !allocationMap.isEmpty()) {
            distributeLeftover(allocationMap, totalDeposit);
        }
        return allocationMap;
    }
}
