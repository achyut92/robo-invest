package com.robo_invest.app.repository;

import com.robo_invest.app.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Customer findByReferenceCode(String referenceCode);
}
