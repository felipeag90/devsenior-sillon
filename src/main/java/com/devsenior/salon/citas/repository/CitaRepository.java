package com.devsenior.salon.citas.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.devsenior.salon.citas.model.Cita;
import com.devsenior.salon.citas.model.EstadoCita;
import java.util.Optional;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    @Query("SELECT c FROM Cita c WHERE c.estilista.id = :estilistaId "
            + "AND c.fecha = :fecha AND c.estado IN :estados "
            + "AND c.horaInicio < :horaFin AND c.horaFin > :horaInicio")
    @Lock(LockModeType.PESSIMISTIC_READ)
    List<Cita> findConflicts(@Param("estilistaId") Long estilistaId,
                             @Param("fecha") LocalDate fecha,
                             @Param("horaInicio") LocalTime horaInicio,
                             @Param("horaFin") LocalTime horaFin,
                             @Param("estados") List<EstadoCita> estados);

    List<Cita> findBySalonId(Long salonId);

    List<Cita> findBySalonIdAndEstilistaId(
            Long salonId,
            Long estilistaId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Cita> findByIdAndSalonIdAndEstilistaId(
            Long id,
            Long salonId,
            Long estilistaId);
}


