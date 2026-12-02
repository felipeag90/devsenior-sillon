package com.devsenior.salon.servicios.controller;


import com.devsenior.salon.servicios.dto.ServicioResponse;
import com.devsenior.salon.servicios.dto.CrearServicioRequest;
import com.devsenior.salon.servicios.service.ServiciosService;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.devsenior.salon.security.UsuarioAutenticado;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Servicios", description = "Controlador para gestionar servicios")
@RestController
@RequestMapping("/api/servicios")
public class ServicioController {

    private final ServiciosService serviciosService;

    public ServicioController(ServiciosService serviciosService) {
        this.serviciosService = serviciosService;
    }

    @GetMapping
    public List<ServicioResponse> getAllServicios(@RequestParam(required = false) Long salonId,
                                                  @AuthenticationPrincipal UsuarioAutenticado actor) {
        return serviciosService.listarServicios(salonId, actor);
    }

    @PostMapping
    public ResponseEntity<ServicioResponse> crear(@Valid @RequestBody CrearServicioRequest request,
                                                  @AuthenticationPrincipal UsuarioAutenticado actor) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviciosService.crearServicio(request, actor));
    }
}