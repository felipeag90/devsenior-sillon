package com.devsenior.salon.citas.controller;

import java.util.List;

import com.devsenior.salon.citas.dto.ActualizarEstadoCitaRequest;
import com.devsenior.salon.citas.dto.CitaResponse;
import com.devsenior.salon.citas.dto.CrearCitaRequest;
import com.devsenior.salon.citas.dto.RecordatorioResponse;
import com.devsenior.salon.citas.model.Cita;
import com.devsenior.salon.citas.service.CitaService;
import com.devsenior.salon.citas.service.RecordatorioService;
import com.devsenior.salon.security.UsuarioAutenticado;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/citas")
public class CitaController {

    private final CitaService citaService;
    private final RecordatorioService recordatorioService;

    public CitaController(
            CitaService citaService,
            RecordatorioService recordatorioService) {

        this.citaService = citaService;
        this.recordatorioService = recordatorioService;
    }

    @PostMapping
    public ResponseEntity<CitaResponse> crear(
            @Valid
            @RequestBody
            CrearCitaRequest request) {

        Cita cita =
                citaService.crearEnLinea(
                        request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(cita));
    }

    @PostMapping("/salon")
    public ResponseEntity<CitaResponse> crearDesdeSalon(
            @Valid
            @RequestBody
            CrearCitaRequest request,
            @AuthenticationPrincipal
            UsuarioAutenticado actor) {

        Cita cita =
                citaService.crearDesdeSalon(
                        request,
                        actor);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(cita));
    }

    @PutMapping("/{id}/estado")
    public CitaResponse actualizarEstado(
            @PathVariable
            Long id,
            @Valid
            @RequestBody
            ActualizarEstadoCitaRequest request,
            @AuthenticationPrincipal
            UsuarioAutenticado actor) {

        Cita cita =
                citaService.actualizarEstado(
                        id,
                        request,
                        actor);

        return toResponse(cita);
    }

    @GetMapping
    public List<CitaResponse> listar(
            @AuthenticationPrincipal
            UsuarioAutenticado actor) {

        return citaService
                .listar(actor)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PostMapping("/{id}/recordatorio")
    public RecordatorioResponse generarRecordatorio(
            @PathVariable
            Long id,
            @AuthenticationPrincipal
            UsuarioAutenticado actor) {

        return recordatorioService.generar(
                id,
                actor);
    }

    private CitaResponse toResponse(
            Cita cita) {

        List<Long> serviciosIds =
                cita.getDetalles()
                        .stream()
                        .map(detalle ->
                                detalle
                                        .getServicio()
                                        .getId())
                        .toList();

        return new CitaResponse(
                cita.getId(),
                cita.getSalon().getId(),
                cita.getCliente().getId(),
                cita.getEstilista().getId(),
                serviciosIds,
                cita.getFecha(),
                cita.getHoraInicio(),
                cita.getHoraFin(),
                cita.getPrecioAcordado(),
                cita.getEstado(),
                cita.getOrigen());
    }
}