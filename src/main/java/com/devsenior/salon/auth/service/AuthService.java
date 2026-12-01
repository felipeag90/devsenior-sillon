package com.devsenior.salon.auth.service;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.devsenior.salon.auth.dto.LoginRequest;
import com.devsenior.salon.auth.dto.RegistroRequest;
import com.devsenior.salon.auth.dto.TokenResponse;
import com.devsenior.salon.security.JwtService;
import com.devsenior.salon.usuarios.model.RolUsuario;
import com.devsenior.salon.usuarios.model.Usuario;
import com.devsenior.salon.usuarios.repository.UsuarioRepository;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final String adminEmail;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            @Value("${ADMIN_EMAIL:felipe@devsenior.com}")
            String adminEmail) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.adminEmail = normalizarEmail(adminEmail);
    }

    @Transactional
    public TokenResponse registrar(RegistroRequest request) {

        String email = normalizarEmail(request.getEmail());

        if (email.equals(adminEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ese correo está reservado para la cuenta administradora");
        }

        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setPassword(
                passwordEncoder.encode(request.getPassword().trim()));
        usuario.setRol(RolUsuario.DUEÑO);

        usuario = usuarioRepository.save(usuario);

        return new TokenResponse(
                jwtService.issue(usuario),
                "Bearer",
                null);
    }

    public TokenResponse iniciarSesion(LoginRequest request) {

        String email = normalizarEmail(request.getEmail());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            email,
                            request.getPassword()));
        } catch (AuthenticationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciales inválidas");
        }

        Usuario usuario = usuarioRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Credenciales inválidas"));

        return new TokenResponse(
                jwtService.issue(usuario),
                "Bearer",
                usuario.getSalon() == null
                        ? null
                        : usuario.getSalon().getSlug());
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}