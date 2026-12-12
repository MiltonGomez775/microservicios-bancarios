package com.banco.clientes.application.service;

import com.banco.clientes.application.port.in.Autenticar;
import com.banco.clientes.application.port.out.CifradorContrasena;
import com.banco.clientes.application.port.out.ClienteRepository;
import com.banco.clientes.application.port.out.ControlIntentos;
import com.banco.clientes.application.port.out.EmisorToken;
import com.banco.clientes.application.port.out.Token;
import com.banco.clientes.domain.exception.AccesoBloqueadoException;
import com.banco.clientes.domain.exception.CredencialesInvalidasException;
import com.banco.clientes.domain.model.Cliente;
import com.banco.clientes.domain.model.Rol;
import java.util.Optional;

public class AutenticacionService implements Autenticar {

    private final ClienteRepository repositorio;
    private final CifradorContrasena cifrador;
    private final EmisorToken emisor;
    private final ControlIntentos intentos;
    private final String usuarioAdmin;
    private final String hashAdmin;
    /** Se compara cuando el usuario no existe, para no revelarlo por el tiempo de respuesta. */
    private final String hashSenuelo;

    public AutenticacionService(ClienteRepository repositorio, CifradorContrasena cifrador,
            EmisorToken emisor, ControlIntentos intentos,
            String usuarioAdmin, String contrasenaAdmin) {
        this.repositorio = repositorio;
        this.cifrador = cifrador;
        this.emisor = emisor;
        this.intentos = intentos;
        this.usuarioAdmin = usuarioAdmin;
        this.hashAdmin = cifrador.cifrar(contrasenaAdmin);
        this.hashSenuelo = cifrador.cifrar("senuelo-sin-uso");
    }

    @Override
    public Token iniciarSesion(String usuario, String contrasena) {
        if (intentos.estaBloqueado(usuario)) {
            throw new AccesoBloqueadoException();
        }
        Token token = usuarioAdmin.equals(usuario)
                ? autenticarAdmin(contrasena)
                : autenticarCliente(usuario, contrasena);
        intentos.registrarExito(usuario);
        return token;
    }

    private Token autenticarAdmin(String contrasena) {
        if (!cifrador.coincide(contrasena, hashAdmin)) {
            throw fallo(usuarioAdmin);
        }
        return emisor.emitir(usuarioAdmin, Rol.ADMIN);
    }

    private Token autenticarCliente(String identificacion, String contrasena) {
        Optional<Cliente> cliente = repositorio.buscarPorIdentificacion(identificacion);
        String hash = cliente.map(Cliente::getContrasenaCifrada).orElse(hashSenuelo);
        boolean coincide = cifrador.coincide(contrasena, hash);
        if (!coincide || cliente.isEmpty() || !cliente.get().isEstado()) {
            throw fallo(identificacion);
        }
        return emisor.emitir(cliente.get().getClienteId().toString(), Rol.CLIENTE);
    }

    private CredencialesInvalidasException fallo(String usuario) {
        intentos.registrarFallo(usuario);
        return new CredencialesInvalidasException();
    }
}
