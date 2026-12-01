package com.devsenior.salon.usuarios.controller;

import java.util.List;
import com.devsenior.salon.usuarios.dto.ActualizarUsuarioRequest;
import com.devsenior.salon.usuarios.dto.CrearUsuarioRequest;
import com.devsenior.salon.usuarios.dto.UsuarioResponse;
import com.devsenior.salon.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.devsenior.salon.security.UsuarioAutenticado;


@RestController
@RequestMapping("/usuarios")

public class UsuarioController {
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody CrearUsuarioRequest request,
                                                 @AuthenticationPrincipal UsuarioAutenticado actor) {
        UsuarioResponse response = usuarioService.crear(request, actor);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<UsuarioResponse> listar(@AuthenticationPrincipal UsuarioAutenticado actor) {
        return usuarioService.listarUsuarios(actor);
    }

    @GetMapping("/{id}")
    public UsuarioResponse buscarPorId(@PathVariable Long id,
                                       @AuthenticationPrincipal UsuarioAutenticado actor) {
        return usuarioService.buscarPorId(id, actor);
    }

    @PutMapping("/{id}")
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody ActualizarUsuarioRequest request,
                                      @AuthenticationPrincipal UsuarioAutenticado actor) {
        return usuarioService.actualizar(id, request, actor);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id,
                                         @AuthenticationPrincipal UsuarioAutenticado actor) {
        usuarioService.eliminar(id, actor);
        return ResponseEntity.noContent().build();
    }
}
