package com.devsenior.salon.chat.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devsenior.salon.chat.dto.SolicitudContactoResponse;
import com.devsenior.salon.chat.model.SolicitudContacto;
import com.devsenior.salon.chat.service.SolicitudContactoService;
import com.devsenior.salon.security.UsuarioAutenticado;

@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudContactoController {

    private final SolicitudContactoService solicitudContactoService;

    public SolicitudContactoController(
            SolicitudContactoService solicitudContactoService) {

        this.solicitudContactoService = solicitudContactoService;
    }

    @GetMapping
    public List<SolicitudContactoResponse> listar(
            @AuthenticationPrincipal
            UsuarioAutenticado actor) {

        return solicitudContactoService
                .listarPorSalon(actor.salonId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PatchMapping("/{id}/atendida")
    public SolicitudContactoResponse marcarAtendida(
            @PathVariable
            Long id,
            @AuthenticationPrincipal
            UsuarioAutenticado actor) {

        SolicitudContacto solicitud =
                solicitudContactoService.marcarAtendida(
                        id,
                        actor.salonId());

        return toResponse(solicitud);
    }

    private SolicitudContactoResponse toResponse(
            SolicitudContacto solicitud) {

        return new SolicitudContactoResponse(
                solicitud.getId(),
                solicitud.getClienteNombre(),
                solicitud.getClienteContacto(),
                solicitud.getMensajes(),
                solicitud.getMotivo(),
                solicitud.getEstado(),
                solicitud.getFechaCreacion());
    }
}