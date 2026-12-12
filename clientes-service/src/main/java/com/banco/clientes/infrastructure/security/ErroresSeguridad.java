package com.banco.clientes.infrastructure.security;

import com.banco.clientes.infrastructure.rest.FechaError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/** Respuestas 401 y 403 con el mismo formato que el resto de errores. */
@Component
public class ErroresSeguridad implements AuthenticationEntryPoint, AccessDeniedHandler {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException error) throws IOException {
        response.setHeader("WWW-Authenticate", "Bearer");
        escribir(response, 401, "Unauthorized", "Se requiere un token válido");
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
            AccessDeniedException error) throws IOException {
        escribir(response, 403, "Forbidden", "No tienes permiso para esta operación");
    }

    private void escribir(HttpServletResponse response, int estado, String titulo, String detalle)
            throws IOException {
        response.setStatus(estado);
        response.setContentType("application/problem+json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("""
                {"title":"%s","status":%d,"detail":"%s","fecha":"%s"}"""
                .formatted(titulo, estado, detalle, FechaError.ahora()));
    }
}
