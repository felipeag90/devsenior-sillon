package com.devsenior.salon.servicios.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devsenior.salon.servicios.model.Servicio;

public interface ServicioRepository extends JpaRepository<Servicio, Long> {

    List<Servicio> findAllBySalonId(Long salonId);

    List<Servicio> findAllBySalonIdAndActivoTrue(Long salonId);
}