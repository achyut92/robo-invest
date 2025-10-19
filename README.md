### Problem statement
A customer can create multiple investment portfolios for different goals (e.g., retirement or emergency funds). Deposits are made via bank transfer using a unique personal reference code that doesn’t indicate which portfolio to fund. To manage this, customers can set up deposit plans—either one-time or monthly—to allocate incoming funds to specific portfolios.

### Assumptions & Considerations

- The Deposit plans are already created by the customer for their required portfolio's/goals
- The incoming Deposits are already stored in database and the total value is considered to be allocated
- In my solution, I've not completed the logic to update Customer's portfolio (net deposit)

### Design Approach

- Allocated to One-time deposit plans first, followed by Monthly plan
- If excess funds available, it's distributed proportionally across the plans
- If lower, the allocation happens to one-time plans and then monthly plans
- [AllocationService.java](https://github.com/achyut92/robo-invest/blob/main/src/main/java/com/robo_invest/app/service/AllocationService.java) handles the allocation of funds

### Testing

An endpoint is exposed at http://localhost:8080/allocate/{customer-id} to execute the allocation service.

The application is configured with a MySQL database, but no dummy data has been initialized as yet.

The test suite located at com/robo_invest/app/service/AllocationServiceTest.java can be used to evaluate various scenarios.
Mock data and a mock repository are used to simplify testing.
