package com.devsenior.salon.pagos.controller;

import com.devsenior.salon.pagos.dto.CheckoutResponse;
import com.devsenior.salon.pagos.model.TipoCompra;
import com.devsenior.salon.pagos.service.StripeService;
import com.devsenior.salon.salon.model.Salon;
import com.devsenior.salon.security.UsuarioAutenticado;
import com.devsenior.salon.usuarios.model.Usuario;
import com.devsenior.salon.usuarios.repository.UsuarioRepository;
import com.stripe.exception.StripeException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pagos")
public class PagoController {

    private final StripeService stripeService;
    private final UsuarioRepository usuarioRepository;

    public PagoController(
            StripeService stripeService,
            UsuarioRepository usuarioRepository) {

        this.stripeService = stripeService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping("/suscripcion")
    public CheckoutResponse suscripcion(
            @AuthenticationPrincipal UsuarioAutenticado actor)
            throws StripeException {

        Usuario usuario =
                obtenerUsuario(actor);

        Salon salon =
                usuario.getSalon();

        String url =
                stripeService.crearCheckout(
                        salon,
                        TipoCompra.SUSCRIPCION_PREMIUM);

        return new CheckoutResponse(url);
    }

    @PostMapping("/creditos")
    public CheckoutResponse creditos(
            @AuthenticationPrincipal UsuarioAutenticado actor)
            throws StripeException {

        Usuario usuario =
                obtenerUsuario(actor);

        Salon salon =
                usuario.getSalon();

        String url =
                stripeService.crearCheckout(
                        salon,
                        TipoCompra.PAQUETE_CREDITOS);

        return new CheckoutResponse(url);
    }

    private Usuario obtenerUsuario(
            UsuarioAutenticado actor) {

        if (actor == null) {
            throw new IllegalStateException(
                    "Usuario no autenticado");
        }

        return usuarioRepository
                .findById(actor.id())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Usuario no encontrado"));
    }
}