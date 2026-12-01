package com.devsenior.salon.pagos.controller;

import com.devsenior.salon.pagos.dto.CheckoutResponse;
import com.devsenior.salon.pagos.model.TipoCompra;
import com.devsenior.salon.pagos.service.StripeService;
import com.devsenior.salon.salon.model.Salon;
import com.devsenior.salon.usuarios.model.Usuario;
import com.devsenior.salon.usuarios.repository.UsuarioRepository;
import com.stripe.exception.StripeException;
import org.springframework.security.core.Authentication;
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
            Authentication authentication)
            throws StripeException {

        Usuario usuario =
                usuarioActual(authentication);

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
            Authentication authentication)
            throws StripeException {

        Usuario usuario =
                usuarioActual(authentication);

        Salon salon =
                usuario.getSalon();

        String url =
                stripeService.crearCheckout(
                        salon,
                        TipoCompra.PAQUETE_CREDITOS);

        return new CheckoutResponse(url);
    }

    private Usuario usuarioActual(
            Authentication authentication) {

        String email =
                authentication.getName();

        return usuarioRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Usuario no encontrado"));
    }
}
