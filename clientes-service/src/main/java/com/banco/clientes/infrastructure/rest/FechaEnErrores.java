package com.banco.clientes.infrastructure.rest;

import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/** Agrega la fecha a todo {@link ProblemDetail} antes de enviarlo. */
@RestControllerAdvice
public class FechaEnErrores implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(
            MethodParameter tipo, Class<? extends HttpMessageConverter<?>> conversor) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object cuerpo, MethodParameter tipo, MediaType contenido,
            Class<? extends HttpMessageConverter<?>> conversor,
            ServerHttpRequest peticion, ServerHttpResponse respuesta) {
        if (cuerpo instanceof ProblemDetail problema) {
            problema.setProperty(FechaError.CAMPO, FechaError.ahora());
        }
        return cuerpo;
    }
}
