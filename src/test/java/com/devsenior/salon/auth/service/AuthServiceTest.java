package com.devsenior.salon.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentCaptor.forClass;
import com.devsenior.salon.auth.dto.RegistroRequest;

import java.time.LocalTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.devsenior.salon.auth.dto.RegistroSalonRequest;
import com.devsenior.salon.salon.model.Salon;
import com.devsenior.salon.salon.repository.SalonRepository;
import com.devsenior.salon.security.JwtService;
import com.devsenior.salon.usuarios.model.RolUsuario;
import com.devsenior.salon.usuarios.model.Usuario;
import com.devsenior.salon.usuarios.repository.UsuarioRepository;

class AuthServiceTest {
    private UsuarioRepository usuarioRepository;
    private SalonRepository salonRepository;
    private PasswordEncoder passwordEncoder;
    private AuthenticationManager authenticationManager;
    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        usuarioRepository = mock(UsuarioRepository.class);
        salonRepository = mock(SalonRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        authenticationManager = mock(AuthenticationManager.class);
        jwtService = mock(JwtService.class);
        authService = new AuthService(usuarioRepository, salonRepository, passwordEncoder,
                authenticationManager, jwtService, "felipe@devsenior.com");

        when(usuarioRepository.existsByEmailIgnoreCase(any())).thenReturn(false);
        when(salonRepository.existsBySlug(any())).thenReturn(false);
        when(passwordEncoder.encode("StrongTestPass123!")).thenReturn("bcrypt-hash");
        when(salonRepository.save(any(Salon.class))).thenAnswer(invocation -> {
            Salon salon = invocation.getArgument(0);
            salon.setId(5L);
            return salon;
        });
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.issue(any(Usuario.class))).thenReturn("signed-jwt");
    }
    @Test
    void registraSalonYDueñoYDefaultsEnUnaOperacion() {

        RegistroRequest request = new RegistroRequest();
        request.setNombreSalon("Peluquería El Niño");
        request.setNombreDueno("Felipe");
        request.setApellidoDueno("Owner");
        request.setEmail("felipe.owner@example.com");
        request.setPassword("password123");

        var response = authService.registrar(request);

        var salonCaptor = forClass(Salon.class);
        var userCaptor = forClass(Usuario.class);

        verify(salonRepository).save(salonCaptor.capture());
        verify(usuarioRepository).save(userCaptor.capture());

        Salon salon = salonCaptor.getValue();
        Usuario owner = userCaptor.getValue();

        assertEquals("peluqueria-el-nino", salon.getSlug());
        assertEquals(10, salon.getCreditosIa());
        assertEquals(LocalTime.of(8, 0), salon.getHoraApertura());
        assertEquals(LocalTime.of(19, 0), salon.getHoraCierre());
        assertEquals(30, salon.getIntervaloAgendaMinutos());

        assertEquals(RolUsuario.DUENO, owner.getRol());
        assertEquals("felipe.owner@example.com", owner.getEmail());
        assertEquals("bcrypt-hash", owner.getPassword());

        assertEquals("peluqueria-el-nino", response.salonSlug());
        assertEquals("signed-jwt", response.token());
    }

    @Test
    void agregaNumeroAlSlugCuandoYaExiste() {
        when(salonRepository.existsBySlug("peluqueria-el-nino")).thenReturn(true);
        when(salonRepository.existsBySlug("peluqueria-el-nino-2")).thenReturn(false);

        var response = authService.registrar(registration());

        assertEquals("peluqueria-el-nino-2", response.salonSlug());
    }

    @Test
    void correoGlobalmenteReservadoParaAdminNoPuedeRegistrarseComoDueno() {
        RegistroSalonRequest request = registration();
        request.setEmail("FELIPE@DEVSENIOR.COM");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> authService.registrar(request));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(salonRepository, never()).save(any(Salon.class));
    }

    @Test
    void rechazaIntervaloFueraDelRangoCon400() {
        RegistroSalonRequest request = registration();
        request.setIntervaloAgendaMinutos(61);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> authService.registrarSalon(request));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void rechazaAperturaPosteriorAlCierreCon409() {
        RegistroSalonRequest request = registration();
        request.setHoraApertura(LocalTime.of(19, 0));
        request.setHoraCierre(LocalTime.of(8, 0));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> authService.registrarSalon(request));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    private RegistroSalonRequest registration() {
        RegistroSalonRequest request = new RegistroSalonRequest();
        request.setNombreSalon("Peluquería El Niño");
        request.setNombreDueno("Felipe");
        request.setApellidoDueno("Dueno");
        request.setEmail("Felipe.Owner@Example.com");
        request.setPassword("StrongTestPass123!");
        return request;
    }
}
