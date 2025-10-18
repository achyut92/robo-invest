package com.robo_invest.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Entity
@Getter
@Builder
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String name;
    @Column(unique = true)
    String referenceCode;
    @OneToMany(mappedBy = "customer")
    Set<Portfolio> portfolios;

    public Optional<Portfolio> getFolioById(Long id) {
        return this.portfolios.stream()
                .filter(folio -> folio.getId().equals(id))
                .findFirst();
    }
}
