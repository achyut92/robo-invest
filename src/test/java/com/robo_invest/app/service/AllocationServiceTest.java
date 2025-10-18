package com.robo_invest.app.service;

import com.robo_invest.app.enums.PlanType;
import com.robo_invest.app.model.Customer;
import com.robo_invest.app.model.Deposit;
import com.robo_invest.app.model.DepositPlan;
import com.robo_invest.app.model.DepositPlanAllocation;
import com.robo_invest.app.model.Portfolio;
import com.robo_invest.app.repository.CustomerRepository;
import com.robo_invest.app.repository.DepositPlanRepository;
import com.robo_invest.app.repository.DepositRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class AllocationServiceTest {

    @Mock
    CustomerRepository customerRepository;
    @Mock
    DepositRepository depositRepository;
    @Mock
    DepositPlanRepository depositPlanRepository;

    @InjectMocks
    AllocationService allocationService;

    static Long highRiskPortfolioId = 321L;
    static Long retirementPortfolioId = 322L;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("Deposited amount allocated as per deposit plan")
    void test_depositEqualsAllocation() {
        Long custId = 123L;
        Customer customer = mockCustomer();
        when(customerRepository.findById(custId)).thenReturn(Optional.ofNullable(customer));
        when(depositRepository.findByReferenceCode(anyString())).thenReturn(mockDeposits(10500, 100));
        when(depositPlanRepository.findByCustomer(any())).thenReturn(mockDepositPlan(customer));
        Map<Long,BigDecimal> allocations = allocationService.allocate(custId);
        assertTrue(allocations.get(highRiskPortfolioId).compareTo(BigDecimal.valueOf(10000)) == 0);
        assertTrue(allocations.get(retirementPortfolioId).compareTo(BigDecimal.valueOf(600)) == 0);
    }

    @Test
    @DisplayName("Deposited amount allocated as per deposit plan and excess distributed proportionally")
    void test_depositGreaterThanAllocation() {
        Long custId = 123L;
        Customer customer = mockCustomer();
        when(customerRepository.findById(custId)).thenReturn(Optional.ofNullable(customer));
        when(depositRepository.findByReferenceCode(anyString())).thenReturn(mockDeposits(10600, 100));
        when(depositPlanRepository.findByCustomer(any())).thenReturn(mockDepositPlan(customer));
        Map<Long,BigDecimal> allocations = allocationService.allocate(custId);
        assertTrue(allocations.get(highRiskPortfolioId).compareTo(BigDecimal.valueOf(10094)) == 0);
        assertTrue(allocations.get(retirementPortfolioId).compareTo(BigDecimal.valueOf(606)) == 0);
    }

    @Test
    @DisplayName("Deposited amount proportionally allocated")
    void test_depositMarginallyLowerThanAllocation() {
        Long custId = 123L;
        Customer customer = mockCustomer();
        when(customerRepository.findById(custId)).thenReturn(Optional.ofNullable(customer));
        when(depositRepository.findByReferenceCode(anyString())).thenReturn(mockDeposits(10400, 100));
        when(depositPlanRepository.findByCustomer(any())).thenReturn(mockDepositPlan(customer));
        Map<Long,BigDecimal> allocations = allocationService.allocate(custId);
        assertTrue(allocations.get(highRiskPortfolioId).compareTo(BigDecimal.valueOf(10000)) == 0);
        assertTrue(allocations.get(retirementPortfolioId).compareTo(BigDecimal.valueOf(500)) == 0);
    }

    @Test
    @DisplayName("Deposited amount fully allocated to single plan")
    void test_depositSignificantlyLowerThanAllocation() {
        Long custId = 123L;
        Customer customer = mockCustomer();
        when(customerRepository.findById(custId)).thenReturn(Optional.ofNullable(customer));
        when(depositRepository.findByReferenceCode(anyString())).thenReturn(mockDeposits(9900, 100));
        when(depositPlanRepository.findByCustomer(any())).thenReturn(mockDepositPlan(customer));
        Map<Long,BigDecimal> allocations = allocationService.allocate(custId);
        assertTrue(allocations.get(highRiskPortfolioId).compareTo(BigDecimal.valueOf(10000)) == 0);
        assertTrue(allocations.get(retirementPortfolioId).compareTo(BigDecimal.valueOf(0)) == 0);
    }

    @Test
    @DisplayName("Deposited amount partially allocated to single plan")
    void test_depositSignificantlyLowerThanSinglePlan() {
        Long custId = 123L;
        Customer customer = mockCustomer();
        when(customerRepository.findById(custId)).thenReturn(Optional.ofNullable(customer));
        when(depositRepository.findByReferenceCode(anyString())).thenReturn(mockDeposits(9000, 100));
        when(depositPlanRepository.findByCustomer(any())).thenReturn(mockDepositPlan(customer));
        Map<Long,BigDecimal> allocations = allocationService.allocate(custId);
        assertTrue(allocations.get(highRiskPortfolioId).compareTo(BigDecimal.valueOf(9100)) == 0);
        assertTrue(allocations.get(retirementPortfolioId).compareTo(BigDecimal.valueOf(0)) == 0);
    }

    Customer mockCustomer() {
        Portfolio p1 = Portfolio.builder().id(321L).name("High Risk").netDeposits(BigDecimal.ZERO).build();
        Portfolio p2 = Portfolio.builder().id(322L).name("Retirement").netDeposits(BigDecimal.ZERO).build();
        Set<Portfolio> portfolios = Set.of(p1, p2);
        Customer mock = Customer.builder()
                .id(123L)
                .name("Test")
                .portfolios(portfolios)
                .referenceCode("123").build();
        return mock;
    }

    List<Deposit> mockDeposits(long deposit1, long deposit2) {
        return List.of(new Deposit(1L, BigDecimal.valueOf(deposit1), "123"),
                new Deposit(2L, BigDecimal.valueOf(deposit2), "123"));
    }

    List<DepositPlan> mockDepositPlan(Customer customer) {
        Portfolio p1 = Portfolio.builder().id(321L).name("High Risk").netDeposits(BigDecimal.ZERO).build();
        Portfolio p2 = Portfolio.builder().id(322L).name("Retirement").netDeposits(BigDecimal.ZERO).build();
        Long highRiskPortfolioId = 321L;
        Long retirementPortfolioId = 322L;
        DepositPlanAllocation dpa1 = DepositPlanAllocation.builder()
                .id(1L)
                .amount(BigDecimal.valueOf(10000))
                .portfolioId(highRiskPortfolioId).build();
        DepositPlanAllocation dpa2 = DepositPlanAllocation.builder()
                .id(2L)
                .amount(BigDecimal.valueOf(500))
                .portfolioId(retirementPortfolioId).build();

        DepositPlanAllocation dpa3 = DepositPlanAllocation.builder()
                .id(1L)
                .amount(BigDecimal.ZERO)
                .portfolioId(highRiskPortfolioId).build();
        DepositPlanAllocation dpa4 = DepositPlanAllocation.builder()
                .id(2L)
                .amount(BigDecimal.valueOf(100))
                .portfolioId(retirementPortfolioId).build();

        DepositPlan dp1 = DepositPlan.builder().type(PlanType.ONE_TIME).customer(customer).allocations(Set.of(dpa1, dpa2)).build();
        DepositPlan dp2 = DepositPlan.builder().type(PlanType.MONTHLY).customer(customer).allocations(Set.of(dpa3, dpa4)).build();
        return List.of(dp1, dp2);
    }
}
