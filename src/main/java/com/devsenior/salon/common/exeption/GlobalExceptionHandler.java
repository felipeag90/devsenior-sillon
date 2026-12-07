package com.devsenior.salon.common.exeption;

import java.time.LocalDateTime;

import com.devsenior.salon.ia.exception.CreditosIaInsuficientesException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import com.devsenior.salon.ia.exception.ProveedorIaNoDisponibleException;
import com.devsenior.salon.ia.exception.RespuestaIaInvalidaException;

@RestControllerAdvice
public class GlobalExceptionHandler
        extends ResponseEntityExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(
                    GlobalExceptionHandler.class);

    @ExceptionHandler(
            ResourceNotFoundException.class)
    public ResponseEntity<RespuestaError>
    manejarNoEncontrado(
            ResourceNotFoundException exception) {

        return construirRespuesta(
                HttpStatus.NOT_FOUND,
                exception.getMessage());
    }

    @ExceptionHandler(
            EmailDuplicadoException.class)
    public ResponseEntity<RespuestaError>
    manejarEmailDuplicado(
            EmailDuplicadoException exception) {

        return construirRespuesta(
                HttpStatus.CONFLICT,
                exception.getMessage());
    }

    @ExceptionHandler(
            CreditosIaInsuficientesException.class)
    public ResponseEntity<RespuestaError>
    manejarCreditosInsuficientes(
            CreditosIaInsuficientesException exception) {

        return construirRespuesta(
                HttpStatus.PAYMENT_REQUIRED,
                exception.getMessage());
    }

    @ExceptionHandler(
            DataIntegrityViolationException.class)
    public ResponseEntity<RespuestaError>
    manejarIntegridad(
            DataIntegrityViolationException exception) {

        return construirRespuesta(
                HttpStatus.CONFLICT,
                "La operación entra en conflicto "
                        + "con datos existentes");
    }

    @ExceptionHandler(
            AuthenticationException.class)
    public ResponseEntity<RespuestaError>
    manejarAutenticacion(
            AuthenticationException exception) {

        return construirRespuesta(
                HttpStatus.UNAUTHORIZED,
                "Credenciales inválidas");
    }

    @ExceptionHandler(
            AccessDeniedException.class)
    public ResponseEntity<RespuestaError>
    manejarAccesoDenegado(
            AccessDeniedException exception) {

        return construirRespuesta(
                HttpStatus.FORBIDDEN,
                "No tiene permiso para realizar esta operación");
    }

    @ExceptionHandler(
            IllegalArgumentException.class)
    public ResponseEntity<RespuestaError>
    manejarArgumentoInvalido(
            IllegalArgumentException exception) {

        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                exception.getMessage());
    }

    @ExceptionHandler(
            IllegalStateException.class)
    public ResponseEntity<RespuestaError>
    manejarConflicto(
            IllegalStateException exception) {

        return construirRespuesta(
                HttpStatus.CONFLICT,
                exception.getMessage());
    }

    @ExceptionHandler(
            RespuestaIaInvalidaException.class)
    public ResponseEntity<RespuestaError>
    manejarRespuestaIaInvalida(
            RespuestaIaInvalidaException exception) {

        return construirRespuesta(
                HttpStatus.BAD_GATEWAY,
                exception.getMessage());
    }

    @ExceptionHandler(
            ProveedorIaNoDisponibleException.class)
    public ResponseEntity<RespuestaError>
    manejarProveedorIaNoDisponible(
            ProveedorIaNoDisponibleException exception) {

        return construirRespuesta(
                HttpStatus.SERVICE_UNAVAILABLE,
                exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<RespuestaError>
    manejarGeneral(
            Exception exception) {

        log.error(
                "Error no controlado al procesar la petición",
                exception);

        return construirRespuesta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error interno. Intente de nuevo");
    }

    private ResponseEntity<RespuestaError>
    construirRespuesta(
            HttpStatus estado,
            String mensaje) {

        String mensajeSeguro =
                mensaje == null || mensaje.isBlank()
                        ? estado.getReasonPhrase()
                        : mensaje;

        RespuestaError respuesta =
                new RespuestaError(
                        estado.value(),
                        estado.getReasonPhrase(),
                        mensajeSeguro,
                        LocalDateTime.now());

        return ResponseEntity
                .status(estado)
                .body(respuesta);
    }
}