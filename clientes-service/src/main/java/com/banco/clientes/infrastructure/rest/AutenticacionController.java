package com.banco.clientes.infrastructure.rest;

import com.banco.clientes.application.port.in.Autenticar;
import com.banco.clientes.application.port.out.Token;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AutenticacionController {

    private final Autenticar autenticar;

    public AutenticacionController(Autenticar autenticar) {
        this.autenticar = autenticar;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        Token token = autenticar.iniciarSesion(request.usuario(), request.contrasena());
        return new LoginResponse(token.valor(), "Bearer", token.expiraEnSegundos());
    }
}
