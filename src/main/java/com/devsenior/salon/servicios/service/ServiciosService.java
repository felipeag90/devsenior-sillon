package com.devsenior.salon.servicios.service;

import java.util.List;

import com.devsenior.salon.salon.repository.SalonRepository;
import com.devsenior.salon.servicios.dto.ServicioResponse;
import com.devsenior.salon.servicios.mapper.ServicoMapper;
import com.devsenior.salon.servicios.model.Servicio;
import com.devsenior.salon.servicios.repository.ServicioRepository;
import com.devsenior.salon.usuarios.model.RolUsuario;
import com.devsenior.salon.usuarios.repository.UsuarioRepository;
import com.devsenior.salon.security.UsuarioAutenticado;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.devsenior.salon.servicios.dto.CrearServicioRequest;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ServiciosService {

    private final ServicioRepository servicioRepository;
    private final SalonRepository salonRepository;
    private final UsuarioRepository usuarioRepository;

    public ServiciosService(ServicioRepository servicioRepository, SalonRepository salonRepository,
                            UsuarioRepository usuarioRepository) {
        this.servicioRepository = servicioRepository;
        this.salonRepository = salonRepository;
        this.usuarioRepository = usuarioRepository;
    }

    private ServicioResponse crearServicio(CrearServicioRequest request) {
        if (request.getDuracionMinutos() == null
                || request.getDuracionMinutos() < 15
                || request.getDuracionMinutos() > 480) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La duración del servicio debe estar entre 15 y 480 minutos");
        }
        if (request.getPrecio() == null || !Double.isFinite(request.getPrecio()) || request.getPrecio() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El precio del servicio no es válido");
        }
        var salon = salonRepository.findById(request.getSalonId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Salón no encontrado"));

        Servicio servicio = new Servicio();
        servicio.setNombre(request.getNombre());
        servicio.setDescripcion(request.getDescripcion());
        servicio.setPrecio(request.getPrecio());
        servicio.setDuracionMinutos(request.getDuracionMinutos());
        servicio.setSalon(salon);

        if (request.getEstilistaId() != null) {
            var estilista = usuarioRepository.findById(request.getEstilistaId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Estilista no encontrado"));
            if (estilista.getSalon() == null || !salon.getId().equals(estilista.getSalon().getId())) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Estilista no encontrado");
            }
            if (estilista.getRol() != RolUsuario.ESTILISTA) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "El usuario seleccionado no es estilista");
            }
            servicio.setEstilista(estilista);
        }

        return ServicoMapper.toResponse(servicioRepository.save(servicio));
    }

    public ServicioResponse crearServicio(CrearServicioRequest request, UsuarioAutenticado actor) {
        if (actor.rol() != RolUsuario.ADMINISTRADOR
                && actor.rol() != RolUsuario.DUEÑO
                && actor.rol() != RolUsuario.ESTILISTA) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes crear servicios");
        }
        if (actor.rol() != RolUsuario.ADMINISTRADOR
                && (actor.salonId() == null || !actor.salonId().equals(request.getSalonId()))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Salón no encontrado");
        }
        if (actor.rol() == RolUsuario.ESTILISTA
                && (request.getEstilistaId() == null || !actor.id().equals(request.getEstilistaId()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Un estilista solo puede asignarse servicios a sí mismo");
        }
        return crearServicio(request);
    }

    public List<ServicioResponse> listarServicios(Long salonId, UsuarioAutenticado actor) {
        if (actor != null && actor.rol() != RolUsuario.ADMINISTRADOR) {
            if (actor.salonId() == null || !actor.salonId().equals(salonId)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Salón no encontrado");
            }
        }
        if (salonId == null) {
            if (actor == null || actor.rol() != RolUsuario.ADMINISTRADOR) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debes indicar el salón");
            }
            return servicioRepository.findAll().stream().map(ServicoMapper::toResponse).toList();
        }
        if (!salonRepository.existsById(salonId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Salón no encontrado");
        }
        return servicioRepository.findAllBySalonId(salonId).stream().map(ServicoMapper::toResponse).toList();
    }

}
