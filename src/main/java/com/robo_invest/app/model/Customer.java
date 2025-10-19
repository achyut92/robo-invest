package com.robo_invest.app.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String name;

    @Column(unique = true)
    String referenceCode;

    @OneToMany(mappedBy = "customer")
    Set<Portfolio> portfolios;

    @OneToMany(mappedBy = "customer")
    Set<DepositPlan> depositPlans;

    /*public Optional<Portfolio> fetchFolioById(Long id) {
        return this.portfolios.stream()
                .filter(folio -> folio.getId().equals(id))
                .findFirst();
    }*/
}
