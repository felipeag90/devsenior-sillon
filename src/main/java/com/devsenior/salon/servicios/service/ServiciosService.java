package com.devsenior.salon.servicios.service;

import java.util.List;

import com.devsenior.salon.salon.repository.SalonRepository;
import com.devsenior.salon.security.UsuarioAutenticado;
import com.devsenior.salon.servicios.dto.CrearServicioRequest;
import com.devsenior.salon.servicios.dto.ServicioResponse;
import com.devsenior.salon.servicios.mapper.ServicoMapper;
import com.devsenior.salon.servicios.model.Servicio;
import com.devsenior.salon.servicios.repository.ServicioRepository;
import com.devsenior.salon.usuarios.model.RolUsuario;
import com.devsenior.salon.usuarios.repository.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ServiciosService {

    private final ServicioRepository servicioRepository;
    private final SalonRepository salonRepository;
    private final UsuarioRepository usuarioRepository;

    public ServiciosService(
            ServicioRepository servicioRepository,
            SalonRepository salonRepository,
            UsuarioRepository usuarioRepository) {

        this.servicioRepository = servicioRepository;
        this.salonRepository = salonRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public ServicioResponse crearServicio(
            CrearServicioRequest request,
            UsuarioAutenticado actor) {

        if (actor == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario no autenticado");
        }

        if (actor.rol() != RolUsuario.ADMINISTRADOR
                && actor.rol() != RolUsuario.DUENO) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No puedes crear servicios");
        }

        if (actor.salonId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Salón no encontrado");
        }

        if (request.getDuracionMinutos() == null
                || request.getDuracionMinutos() < 15
                || request.getDuracionMinutos() > 480) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La duración del servicio debe estar entre 15 y 480 minutos");
        }

        if (request.getPrecio() == null
                || request.getPrecio() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El precio del servicio no es válido");
        }

        var salon = salonRepository.findById(actor.salonId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Salón no encontrado"));

        Servicio servicio = new Servicio();
        servicio.setNombre(request.getNombre());
        servicio.setDescripcion(request.getDescripcion());
        servicio.setPrecio(request.getPrecio());
        servicio.setDuracionMinutos(request.getDuracionMinutos());
        servicio.setSalon(salon);

        return ServicoMapper.toResponse(
                servicioRepository.save(servicio));
    }

    public List<ServicioResponse> listarServicios(
            Long salonId,
            UsuarioAutenticado actor) {

        if (actor != null
                && actor.rol() != RolUsuario.ADMINISTRADOR) {

            salonId = actor.salonId();
        }

        if (salonId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debes indicar el salón");
        }

        return servicioRepository.findAllBySalonId(salonId)
                .stream()
                .map(ServicoMapper::toResponse)
                .toList();
    }
}