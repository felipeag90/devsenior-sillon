package com.devsenior.salon.servicios.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import com.devsenior.salon.salon.model.Salon;
import com.devsenior.salon.salon.repository.SalonRepository;
import com.devsenior.salon.servicios.dto.CrearServicioRequest;
import com.devsenior.salon.servicios.model.Servicio;
import com.devsenior.salon.servicios.repository.ServicioRepository;
import com.devsenior.salon.security.UsuarioAutenticado;
import com.devsenior.salon.usuarios.model.RolUsuario;
import com.devsenior.salon.usuarios.model.Usuario;
import com.devsenior.salon.usuarios.repository.UsuarioRepository;

class ServiciosServiceTest {

    private ServicioRepository servicioRepository;
    private SalonRepository salonRepository;
    private UsuarioRepository usuarioRepository;
    private ServiciosService serviciosService;
    private Salon salon;

    @BeforeEach
    void setUp() {
        servicioRepository = mock(ServicioRepository.class);
        salonRepository = mock(SalonRepository.class);
        usuarioRepository = mock(UsuarioRepository.class);
        serviciosService = new ServiciosService(servicioRepository, salonRepository, usuarioRepository);
        salon = new Salon();
        salon.setId(1L);
        when(salonRepository.findById(1L)).thenReturn(Optional.of(salon));
        when(servicioRepository.save(any(Servicio.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void creaServicioEnElSalonDelEstilista() {
        Usuario estilista = new Usuario();
        estilista.setId(2L);
        estilista.setRol(RolUsuario.ESTILISTA);
        estilista.setSalon(salon);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(estilista));

        var response = serviciosService.crearServicio(request(2L, 30),
                new UsuarioAutenticado(2L, "stylist@example.com", RolUsuario.ESTILISTA, 1L));

        assertEquals(2L, response.getEstilistaId());
        assertEquals("Corte de cabello", response.getNombre());
    }

    @Test
    void rechazaEstilistaDeOtroSalon() {
        Salon otroSalon = new Salon();
        otroSalon.setId(9L);
        Usuario estilista = new Usuario();
        estilista.setId(2L);
        estilista.setRol(RolUsuario.ESTILISTA);
        estilista.setSalon(otroSalon);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(estilista));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> serviciosService.crearServicio(request(2L, 30),
                        new UsuarioAutenticado(3L, "owner@example.com", RolUsuario.DUENO, 1L)));

        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(servicioRepository, never()).save(any(Servicio.class));
    }

    @Test
    void rechazaDuracionesFueraDelRango() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> serviciosService.crearServicio(request(null, 481),
                        new UsuarioAutenticado(3L, "owner@example.com", RolUsuario.DUENO, 1L)));

        assertEquals("La duración del servicio debe estar entre 15 y 480 minutos", exception.getReason());
        verify(salonRepository, never()).findById(1L);
    }

    private CrearServicioRequest request(Long estilistaId, int duration) {
        CrearServicioRequest request = new CrearServicioRequest();
        request.setNombre("Corte de cabello");
        request.setDescripcion("Corte personalizado");
        request.setSalonId(1L);
        request.setEstilistaId(estilistaId);
        request.setPrecio(25.0);
        request.setDuracionMinutos(duration);
        return request;
    }
}
