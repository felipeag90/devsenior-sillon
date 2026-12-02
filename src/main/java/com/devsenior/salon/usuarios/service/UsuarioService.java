package com.devsenior.salon.usuarios.service;

import java.util.List;

import com.devsenior.salon.servicios.repository.ServicioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.devsenior.salon.usuarios.dto.ActualizarUsuarioRequest;
import com.devsenior.salon.usuarios.dto.CrearUsuarioRequest;
import com.devsenior.salon.usuarios.dto.UsuarioResponse;
import com.devsenior.salon.usuarios.mapper.UsuarioMapper;
import com.devsenior.salon.usuarios.model.RolUsuario;
import com.devsenior.salon.usuarios.model.Usuario;
import com.devsenior.salon.usuarios.repository.UsuarioRepository;
import com.devsenior.salon.salon.repository.SalonRepository;
import com.devsenior.salon.security.UsuarioAutenticado;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final SalonRepository salonRepository;
    private final PasswordEncoder passwordEncoder;
    private final ServicioRepository servicioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository, SalonRepository salonRepository,
                          PasswordEncoder passwordEncoder, ServicioRepository servicioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.salonRepository = salonRepository;
        this.passwordEncoder = passwordEncoder;
        this.servicioRepository = servicioRepository;
    }

    public UsuarioResponse crear(CrearUsuarioRequest request, UsuarioAutenticado actor) {
        if (actor.rol() != RolUsuario.ADMINISTRADOR && actor.rol() != RolUsuario.DUENO) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el dueno puede administrar usuarios");
        }
        if (request.getRol() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rol es obligatorio");
        }
        if (request.getRol() == RolUsuario.ADMINISTRADOR
                || request.getRol() == RolUsuario.DUENO && actor.rol() != RolUsuario.ADMINISTRADOR) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes crear ese rol");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setEmail(request.getEmail().trim().toLowerCase(java.util.Locale.ROOT));
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setRol(request.getRol());

        if (request.getRol() == RolUsuario.ESTILISTA
                && request.getServicioIds() != null
                && !request.getServicioIds().isEmpty()) {

            usuario.setServicios(
                    servicioRepository.findAllById(
                            request.getServicioIds()));
        }

        if (actor.salonId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Salón no encontrado");
        }

        usuario.setSalon(
                salonRepository.findById(actor.salonId())
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Salón no encontrado")));


        try {
            return UsuarioMapper.toResponse(usuarioRepository.save(usuario));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }
    }

    public List<UsuarioResponse> listarUsuarios(UsuarioAutenticado actor) {
        List<Usuario> usuarios = actor.rol() == RolUsuario.ADMINISTRADOR
                ? usuarioRepository.findAll()
                : usuarioRepository.findAllBySalonId(requireSalon(actor));
        return usuarios.stream()
                .map(UsuarioMapper::toResponse)
                .toList();
    }

    public UsuarioResponse buscarPorId(Long id, UsuarioAutenticado actor) {
        Usuario usuario = buscarUsuario(id, actor);
        return UsuarioMapper.toResponse(usuario);
    }

    public UsuarioResponse actualizar(Long id, ActualizarUsuarioRequest request, UsuarioAutenticado actor) {
        validarAdministradorODueno(actor);
        Usuario usuario = buscarUsuario(id, actor);
        usuario.setNombre(request.getNombre());
        return UsuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    public void eliminar(Long id, UsuarioAutenticado actor) {
        validarAdministradorODueno(actor);
        Usuario usuario = buscarUsuario(id, actor);
        usuarioRepository.delete(usuario);
    }

    private Usuario buscarUsuario(Long id, UsuarioAutenticado actor) {
        return (actor.rol() == RolUsuario.ADMINISTRADOR
                ? usuarioRepository.findById(id)
                : usuarioRepository.findByIdAndSalonId(id, requireSalon(actor)))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private Long requireSalon(UsuarioAutenticado actor) {
        if (actor.salonId() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        return actor.salonId();
    }

    private void validarAdministradorODueno(UsuarioAutenticado actor) {
        if (actor.rol() != RolUsuario.ADMINISTRADOR && actor.rol() != RolUsuario.DUENO) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el dueno puede administrar usuarios");
        }
    }
}
