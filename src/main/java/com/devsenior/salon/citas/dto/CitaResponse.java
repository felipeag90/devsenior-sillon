package com.devsenior.salon.citas.dto;

        import java.math.BigDecimal;
        import java.time.LocalDate;
        import java.time.LocalTime;

        import com.devsenior.salon.citas.model.EstadoCita;
        import com.devsenior.salon.citas.model.OrigenCita;
        import java.util.List;

        public record CitaResponse(
                Long id,
                Long salonId,
                Long clienteId,
                Long estilistaId,
                List<Long> serviciosIds,
                LocalDate fecha,
                LocalTime horaInicio,
                LocalTime horaFin,
                BigDecimal precioAcordado,
                EstadoCita estado,
                OrigenCita origen) {
        }