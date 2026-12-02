package com.devsenior.salon.citas.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.devsenior.salon.citas.model.DetalleCita;
import com.devsenior.salon.citas.dto.CrearCitaRequest;
import com.devsenior.salon.citas.dto.ActualizarEstadoCitaRequest;
import com.devsenior.salon.citas.model.Cita;
import com.devsenior.salon.citas.model.EstadoCita;
import com.devsenior.salon.citas.model.OrigenCita;
import com.devsenior.salon.security.UsuarioAutenticado;
import com.devsenior.salon.citas.repository.CitaRepository;
import com.devsenior.salon.salon.repository.SalonRepository;
import com.devsenior.salon.servicios.repository.ServicioRepository;
import com.devsenior.salon.usuarios.model.RolUsuario;
import com.devsenior.salon.usuarios.repository.UsuarioRepository;
import com.devsenior.salon.clientes.model.Cliente;
import com.devsenior.salon.clientes.repository.ClienteRepository;

@Service
public class CitaService {


    private final CitaRepository citaRepository;
    private final SalonRepository salonRepository;
    private final UsuarioRepository usuarioRepository;
    private final ServicioRepository servicioRepository;
    private final ClienteRepository clienteRepository;

    public CitaService(
            CitaRepository citaRepository,
            SalonRepository salonRepository,
            UsuarioRepository usuarioRepository,
            ServicioRepository servicioRepository,
            ClienteRepository clienteRepository) {

        this.citaRepository = citaRepository;
        this.salonRepository = salonRepository;
        this.usuarioRepository = usuarioRepository;
        this.servicioRepository = servicioRepository;
        this.clienteRepository = clienteRepository;
    }


    @Transactional
    public Cita crearEnLinea(CrearCitaRequest request) {
        return crear(request, OrigenCita.EN_LINEA);
    }

    private Cita crear(CrearCitaRequest request, OrigenCita origen) {
        var salon = salonRepository.findById(request.getSalonId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Salón no encontrado"));
        return crearEnSalon(salon, request, origen);
    }

    @Transactional
    public Cita crearDesdeSalon(CrearCitaRequest request, UsuarioAutenticado actor) {
        boolean personalDelSalon = actor.rol() == RolUsuario.DUENO
                || actor.rol() == RolUsuario.ESTILISTA
                || actor.rol() == RolUsuario.BARBERO;
        if (!personalDelSalon && actor.rol() != RolUsuario.ADMINISTRADOR) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes crear citas desde el salón");
        }
        if (actor.rol() == RolUsuario.ADMINISTRADOR && request.getSalonId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debes indicar el salón");
        }
        if (actor.rol() != RolUsuario.ADMINISTRADOR
                && (actor.salonId() == null || !actor.salonId().equals(request.getSalonId()))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Salón no encontrado");
        }
        Long salonId = actor.rol() == RolUsuario.ADMINISTRADOR ? request.getSalonId() : actor.salonId();
        var salon = salonRepository.findById(salonId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Salón no encontrado"));
        return crearEnSalon(salon, request, OrigenCita.SALON);
    }

    private Cita crearEnSalon(com.devsenior.salon.salon.model.Salon salon,
                              CrearCitaRequest request, OrigenCita origen) {
        String telefono = normalizarTelefono(request.getClienteTelefono());
        Cliente cliente = clienteRepository
                .findBySalonIdAndTelefono(
                        salon.getId(),
                        telefono)
                .orElseGet(() -> crearCliente(
                        salon,
                        request,
                        telefono));
        var estilista = usuarioRepository.findByIdForUpdate(request.getEstilistaId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Estilista no encontrado"));

        var servicios = servicioRepository.findAllById(
                request.getServicioIds());

        if (servicios.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontraron servicios");
        }

        if (servicios.size() != request.getServicioIds().size()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Uno o más servicios no existen");
        }

        if (!sameShop(
                salon.getId(),
                estilista.getSalon() == null
                        ? null
                        : estilista.getSalon().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Profesional no encontrado");
        }

        for (var servicio : servicios) {

            if (!sameShop(
                    salon.getId(),
                    servicio.getSalon() == null
                            ? null
                            : servicio.getSalon().getId())) {

                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Servicio no encontrado");
            }

            if (!estilista.getServicios().contains(servicio)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El servicio no está asignado al estilista");
            }
        }

        int duration = servicios.stream()
                .mapToInt(s -> s.getDuracionMinutos())
                .sum();
        if (duration < 15 || duration > 480)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La duración del servicio debe estar entre 15 y 480 minutos");
        boolean precioInvalido = servicios.stream()
                .anyMatch(s -> s.getPrecio() == null || s.getPrecio() < 0);

        if (precioInvalido) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Uno de los servicios tiene precio inválido");
        }
        if (request.getFecha().isBefore(LocalDate.now()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pueden reservar citas en fechas pasadas");
        if (request.getFecha().getDayOfWeek() == DayOfWeek.SUNDAY)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El salón está cerrado los domingos");
        if (request.getFecha().isEqual(LocalDate.now()) && !request.getHoraInicio().isAfter(LocalTime.now()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pueden reservar horarios pasados");

        long minutosDesdeApertura = java.time.Duration.between(salon.getHoraApertura(), request.getHoraInicio()).toMinutes();
        if (minutosDesdeApertura % salon.getIntervaloAgendaMinutos() != 0
                || request.getHoraInicio().getSecond() != 0
                || request.getHoraInicio().getNano() != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La hora debe coincidir con el intervalo de agenda de " + salon.getIntervaloAgendaMinutos() + " minutos");
        }

        LocalTime fin = request.getHoraInicio().plusMinutes(duration);

        if (request.getHoraInicio().isBefore(salon.getHoraApertura()) || !fin.isAfter(request.getHoraInicio())
                || fin.isAfter(salon.getHoraCierre()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La cita debe estar dentro del horario " + salon.getHoraApertura() + "-" + salon.getHoraCierre());

        if (!citaRepository.findConflicts(estilista.getId(), request.getFecha(),
                request.getHoraInicio(), fin,
                List.of(EstadoCita.PENDIENTE, EstadoCita.CONFIRMADA, EstadoCita.RESERVADA)).isEmpty())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El estilista ya tiene una cita en ese horario");

        Cita cita = new Cita();
        cita.setSalon(salon);
        cita.setCliente(cliente);
        cita.setEstilista(estilista);

        cita.setFecha(request.getFecha());
        cita.setHoraInicio(request.getHoraInicio());
        cita.setHoraFin(fin);
        double precioTotal = servicios.stream()
                .mapToDouble(s -> s.getPrecio())
                .sum();

        cita.setPrecioAcordado(
                BigDecimal.valueOf(precioTotal)
                        .setScale(2, RoundingMode.HALF_UP));
        cita.setOrigen(origen);
        cita.setEstado(origen == OrigenCita.SALON
                ? EstadoCita.CONFIRMADA : EstadoCita.PENDIENTE);

        for (var servicio : servicios) {

            DetalleCita detalle = new DetalleCita();

            detalle.setCita(cita);
            detalle.setServicio(servicio);

            cita.getDetalles().add(detalle);
        }
        return citaRepository.save(cita);
    }

    @Transactional
    public Cita actualizarEstado(Long citaId, ActualizarEstadoCitaRequest request, UsuarioAutenticado actor) {
        if (actor.rol() != RolUsuario.ESTILISTA || actor.salonId() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el estilista asignado puede actualizar la cita");
        }

        Cita cita = citaRepository.findByIdAndSalonIdAndEstilistaId(citaId, actor.salonId(), actor.id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita no encontrada"));
        if (request.getEstado() != EstadoCita.COMPLETADA && request.getEstado() != EstadoCita.NO_ASISTIO) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo se permite cambiar el estado a COMPLETADA o NO_ASISTIO");
        }
        if (cita.getEstado() == EstadoCita.COMPLETADA || cita.getEstado() == EstadoCita.NO_ASISTIO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cita ya tiene un estado final");
        }
        cita.setEstado(request.getEstado());
        return citaRepository.save(cita);
    }

    private Cliente crearCliente(
            com.devsenior.salon.salon.model.Salon salon,
            CrearCitaRequest request,
            String telefono) {

        if (request.getClienteNombre() == null
                || request.getClienteNombre().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El nombre es obligatorio para registrar un cliente nuevo");
        }

        Cliente cliente = new Cliente();

        cliente.setNombre(
                request.getClienteNombre().trim());

        cliente.setApellido(
                request.getClienteApellido() == null
                        ? null
                        : request.getClienteApellido().trim());

        cliente.setTelefono(telefono);

        cliente.setSalon(salon);

        try {
            return clienteRepository.save(cliente);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un cliente con ese teléfono en el salón");
        }
    }


    private String normalizarTelefono(String telefonoIngresado) {
        if (telefonoIngresado == null || telefonoIngresado.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El teléfono del cliente es obligatorio");
        }
        String telefono = telefonoIngresado.trim();
        String digitos = telefono.replaceAll("\\D", "");
        if (digitos.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El teléfono debe contener dígitos");
        }
        return (telefono.startsWith("+") ? "+" : "") + digitos;
    }

    public List<Cita> listar(UsuarioAutenticado actor) {
        System.out.println("ACTOR = " + actor);


        if (actor.rol() == RolUsuario.DUENO) {

            return citaRepository.findBySalonId(
                    actor.salonId());
        }

        if (actor.rol() == RolUsuario.ESTILISTA) {

            return citaRepository.findBySalonIdAndEstilistaId(
                    actor.salonId(),
                    actor.id());
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "No autorizado");
    }

    private boolean sameShop(Long salonId1, Long salonId2) {
        return salonId1 != null && salonId1.equals(salonId2);
    }

}