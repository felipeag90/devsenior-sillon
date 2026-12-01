package com.devsenior.salon.servicios.repository;


import com.devsenior.salon.servicios.model.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServicioRepository extends JpaRepository<Servicio, Long> {
    List<Servicio> findAllBySalonId(Long salonId);
}
