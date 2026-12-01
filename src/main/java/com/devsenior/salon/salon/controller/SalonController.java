package com.devsenior.salon.salon.controller;

import java.util.List;

import com.devsenior.salon.auth.dto.RegistroSalonRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.devsenior.salon.salon.model.Salon;
import com.devsenior.salon.salon.repository.SalonRepository;
import com.devsenior.salon.security.UsuarioAutenticado;
import com.devsenior.salon.usuarios.model.RolUsuario;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.devsenior.salon.auth.dto.RegistroSalonRequest;
import com.devsenior.salon.salon.service.SalonService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;



@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/salones")
public class SalonController {

    private final SalonRepository salonRepository;
    private final SalonService salonService;

    public SalonController(
            SalonRepository salonRepository,
            SalonService salonService) {

        this.salonRepository = salonRepository;
        this.salonService = salonService;
    }

    @GetMapping
    public List<Salon> listar() {
        return salonRepository.findAll();
    }

    @GetMapping("/{id}")
    public Salon buscarPorId(@PathVariable Long id, @AuthenticationPrincipal UsuarioAutenticado actor) {
        if (actor.rol() != RolUsuario.ADMINISTRADOR
                && (actor.salonId() == null || !actor.salonId().equals(id))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Salón no encontrado");
        }
        return salonRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Salón no encontrado"));
    }
    @PostMapping
    public Salon crearSalon(
            @Valid @RequestBody RegistroSalonRequest request,
            @AuthenticationPrincipal UsuarioAutenticado actor) {

        System.out.println("ACTOR:");
        System.out.println(actor);

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        System.out.println("AUTH:");
        System.out.println(auth);

        return salonService.crearSalon(request, actor);
    }
}
