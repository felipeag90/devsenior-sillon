package com.devsenior.salon.salon.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devsenior.salon.salon.model.Salon;

public interface SalonRepository extends JpaRepository<Salon, Long> {
    boolean existsBySlug(String slug);
}
