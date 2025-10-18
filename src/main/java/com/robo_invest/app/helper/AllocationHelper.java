package com.robo_invest.app.helper;

import com.robo_invest.app.model.DepositPlanAllocation;
import com.robo_invest.app.model.Portfolio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

public class AllocationHelper {
    private static final RoundingMode ALLOCATION_ROUNDING = RoundingMode.HALF_UP;

    public static BigDecimal applyPlanAllocation(List<DepositPlanAllocation> planAllocations, BigDecimal remainingDeposit, Map<Long, BigDecimal> allocationMap) {

        BigDecimal plannedAmount = planAllocations.stream()
                .map(DepositPlanAllocation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal origDepositAmt = remainingDeposit;

        boolean isDepositAmountSufficient = remainingDeposit.compareTo(plannedAmount) >= 0;

        for (DepositPlanAllocation plan : planAllocations) {
            boolean isRemainingDepositSufficient = plan.getAmount().compareTo(remainingDeposit) >= 0;
            BigDecimal allocated = calculateAllocationAmount(
                    isDepositAmountSufficient, origDepositAmt, remainingDeposit,
                    isRemainingDepositSufficient, plan.getAmount(), plannedAmount
            );
            allocationMap.merge(plan.getPortfolioId(), allocated, BigDecimal::add);
            remainingDeposit = remainingDeposit.subtract(allocated);
        }
        return remainingDeposit;
    }

    private static BigDecimal calculateAllocationAmount(boolean isDepositAmountSufficient, BigDecimal origDepositAmt,
                                                 BigDecimal remainingDeposit, boolean isRemainingDepositSufficient,
                                                 BigDecimal planAmount, BigDecimal plannedAmount) {
        if (isRemainingDepositSufficient) {
            return remainingDeposit;
        } else if (isDepositAmountSufficient) {
            return planAmount;
        } else {
            return planAmount.divide(plannedAmount, 2, ALLOCATION_ROUNDING).multiply(origDepositAmt);
        }
    }

    public static void distributeLeftover(Map<Long, BigDecimal> allocationMap, BigDecimal leftover) {
        BigDecimal totalCurrentAlloc = allocationMap.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        for (Map.Entry<Long, BigDecimal> entry : allocationMap.entrySet()) {
            BigDecimal ratio = entry.getValue().divide(totalCurrentAlloc, 2, RoundingMode.HALF_UP);
            BigDecimal extra = leftover.multiply(ratio);
            allocationMap.merge(entry.getKey(), extra, BigDecimal::add);
        }
    }
}
