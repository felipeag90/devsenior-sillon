package com.devsenior.salon.salon.service;

import java.time.LocalTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.devsenior.salon.auth.dto.RegistroSalonRequest;
import com.devsenior.salon.salon.model.Salon;
import com.devsenior.salon.salon.repository.SalonRepository;
import com.devsenior.salon.security.UsuarioAutenticado;
import com.devsenior.salon.usuarios.model.Usuario;
import com.devsenior.salon.usuarios.repository.UsuarioRepository;

@Service
public class SalonService {

    private final SalonRepository salonRepository;
    private final UsuarioRepository usuarioRepository;

    public SalonService(
            SalonRepository salonRepository,
            UsuarioRepository usuarioRepository) {

        this.salonRepository = salonRepository;
        this.usuarioRepository = usuarioRepository;
    }

    private LocalTime convertirHora(String valor) {

        if (valor == null || valor.isBlank()) {
            return null;
        }

        valor = valor.trim();

        if (valor.matches("\\d{1,2}")) {
            return LocalTime.of(Integer.parseInt(valor), 0);
        }

        if (valor.matches("\\d{1,2}:\\d{2}")) {
            return LocalTime.parse(valor);
        }

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Formato de hora inválido. Ejemplo válido: 08:00");
    }

    @Transactional
    public Salon crearSalon(
            RegistroSalonRequest request,
            UsuarioAutenticado actor) {

        Usuario usuario = usuarioRepository
                .findById(actor.id())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"));

        if (usuario.getSalon() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El usuario ya tiene un salón asociado");
        }

        LocalTime apertura = request.getHoraApertura() == null
                ? LocalTime.of(8, 0)
                : convertirHora(request.getHoraApertura());

        LocalTime cierre = request.getHoraCierre() == null
                ? LocalTime.of(19, 0)
                : convertirHora(request.getHoraCierre());

        Integer intervalo = request.getIntervaloAgendaMinutos() == null
                ? 30
                : request.getIntervaloAgendaMinutos();

        Salon salon = new Salon();

        salon.setNombre(request.getNombreSalon().trim());
        salon.setSlug(generarSlugUnico(request.getNombreSalon()));

        salon.setHoraApertura(apertura);
        salon.setHoraCierre(cierre);
        salon.setIntervaloAgendaMinutos(intervalo);

        salon = salonRepository.save(salon);

        usuario.setNombre(request.getNombreDueño().trim());
        usuario.setApellido(request.getApellidoDueño().trim());
        usuario.setSalon(salon);

        usuarioRepository.save(usuario);

        return salon;
    }

    private String generarSlugUnico(String nombreSalon) {

        String slugBase = Salon.generarSlugBase(nombreSalon);
        String slug = slugBase;

        int sufijo = 2;

        while (salonRepository.existsBySlug(slug)) {
            slug = slugBase + "-" + sufijo++;
        }

        return slug;
    }
}