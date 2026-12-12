package com.banco.cuentas.infrastructure.rest;

import com.banco.cuentas.domain.exception.ClienteNoDisponibleException;
import com.banco.cuentas.domain.exception.ClienteNoEncontradoException;
import com.banco.cuentas.domain.exception.ConflictoConcurrenciaException;
import com.banco.cuentas.domain.exception.CuentaDuplicadaException;
import com.banco.cuentas.domain.exception.CuentaInactivaException;
import com.banco.cuentas.domain.exception.CuentaNoEncontradaException;
import com.banco.cuentas.domain.exception.DatoInvalidoException;
import com.banco.cuentas.domain.exception.MovimientoNoEncontradoException;
import com.banco.cuentas.domain.exception.MovimientoNoModificableException;
import com.banco.cuentas.domain.exception.SaldoNoDisponibleException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Errores en formato ProblemDetail (RFC 9457). Los mensajes al cliente no
 * incluyen trazas, SQL ni los valores recibidos (OWASP A10).
 */
@RestControllerAdvice
public class ManejadorErrores extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ManejadorErrores.class);

    /** Identificador estable para quien consume la API: el texto puede cambiar, este no. */
    private static final String CODIGO_SALDO_NO_DISPONIBLE = "SALDO_NO_DISPONIBLE";

    @ExceptionHandler({CuentaNoEncontradaException.class, MovimientoNoEncontradoException.class,
            ClienteNoEncontradoException.class})
    ProblemDetail noEncontrado(RuntimeException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, error.getMessage());
    }

    @ExceptionHandler({CuentaDuplicadaException.class, ConflictoConcurrenciaException.class,
            MovimientoNoModificableException.class})
    ProblemDetail conflicto(RuntimeException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, error.getMessage());
    }

    /** La petición es correcta, pero una regla del negocio la impide. */
    @ExceptionHandler(SaldoNoDisponibleException.class)
    ProblemDetail saldoNoDisponible(SaldoNoDisponibleException error) {
        ProblemDetail problema = reglaDeNegocio(error);
        problema.setProperty("codigo", CODIGO_SALDO_NO_DISPONIBLE);
        return problema;
    }

    @ExceptionHandler({CuentaInactivaException.class, ClienteNoDisponibleException.class})
    ProblemDetail reglaDeNegocio(RuntimeException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, error.getMessage());
    }

    @ExceptionHandler(DatoInvalidoException.class)
    ProblemDetail datoInvalido(DatoInvalidoException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, error.getMessage());
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail inesperado(Exception error) {
        LOG.error("Error no controlado", error);
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException error, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Hay campos no válidos");
        List<String> errores = error.getBindingResult().getFieldErrors().stream()
                .map(campo -> campo.getField() + ": " + campo.getDefaultMessage())
                .sorted()
                .toList();
        problema.setProperty("errores", errores);
        return handleExceptionInternal(error, problema, headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException error, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        return peticionInvalida(error, headers, request,
                "El cuerpo no es un JSON válido o incluye campos o valores no admitidos");
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException error, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        return peticionInvalida(error, headers, request, "Un parámetro tiene un formato no válido");
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException error, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        return peticionInvalida(error, headers, request, "Un parámetro está fuera del rango permitido");
    }

    private ResponseEntity<Object> peticionInvalida(
            Exception error, HttpHeaders headers, WebRequest request, String detalle) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detalle);
        return handleExceptionInternal(error, problema, headers, HttpStatus.BAD_REQUEST, request);
    }
}
