package com.devsenior.salon.citas.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import com.devsenior.salon.citas.dto.ActualizarEstadoCitaRequest;
import com.devsenior.salon.citas.dto.CitaResponse;
import com.devsenior.salon.citas.dto.CrearCitaRequest;
import com.devsenior.salon.citas.model.Cita;
import com.devsenior.salon.citas.service.CitaService;
import com.devsenior.salon.security.UsuarioAutenticado;
import java.util.List;

@RestController
@RequestMapping("/citas")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @PostMapping
    public ResponseEntity<CitaResponse> crear(@Valid @RequestBody CrearCitaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(citaService.crearEnLinea(request)));
    }

    @PostMapping("/salon")
    public ResponseEntity<CitaResponse> crearDesdeSalon(@Valid @RequestBody CrearCitaRequest request,
                                                        @AuthenticationPrincipal UsuarioAutenticado actor) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(citaService.crearDesdeSalon(request, actor)));
    }

    @PutMapping("/{id}/estado")
    public CitaResponse actualizarEstado(@PathVariable Long id,
                                         @Valid @RequestBody ActualizarEstadoCitaRequest request,
                                         @AuthenticationPrincipal UsuarioAutenticado actor) {
        return toResponse(citaService.actualizarEstado(id, request, actor));
    }

    private CitaResponse toResponse(Cita cita) {

        List<Long> serviciosIds = cita.getDetalles()
                .stream()
                .map(detalle -> detalle.getServicio().getId())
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
                cita.getOrigen()
        );

    }
}