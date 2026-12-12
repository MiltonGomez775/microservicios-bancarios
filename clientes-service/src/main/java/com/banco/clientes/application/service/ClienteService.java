package com.banco.clientes.application.service;

import com.banco.clientes.application.port.in.CambiosCliente;
import com.banco.clientes.application.port.in.ComandoCliente;
import com.banco.clientes.application.port.in.GestionarClientes;
import com.banco.clientes.application.port.out.CifradorContrasena;
import com.banco.clientes.application.port.out.ClienteRepository;
import com.banco.clientes.application.port.out.Pagina;
import com.banco.clientes.application.port.out.RegistroEventos;
import com.banco.clientes.application.port.out.Transaccion;
import com.banco.clientes.domain.exception.ClienteDuplicadoException;
import com.banco.clientes.domain.exception.ClienteNoEncontradoException;
import com.banco.clientes.domain.model.Cliente;
import com.banco.clientes.domain.model.DatosPersona;
import java.util.Objects;
import java.util.UUID;

public class ClienteService implements GestionarClientes {

    private final ClienteRepository repositorio;
    private final CifradorContrasena cifrador;
    private final RegistroEventos eventos;
    private final Transaccion transaccion;

    public ClienteService(ClienteRepository repositorio, CifradorContrasena cifrador,
            RegistroEventos eventos, Transaccion transaccion) {
        this.repositorio = repositorio;
        this.cifrador = cifrador;
        this.eventos = eventos;
        this.transaccion = transaccion;
    }

    @Override
    public Cliente crear(ComandoCliente comando) {
        verificarIdentificacionLibre(comando.datos().identificacion());
        Cliente cliente = Cliente.nuevo(
                comando.datos(), cifrador.cifrar(comando.contrasena()), comando.estado());
        return guardarYAvisar(cliente);
    }

    @Override
    public Cliente obtener(UUID clienteId) {
        return repositorio.buscarPorClienteId(clienteId)
                .orElseThrow(() -> new ClienteNoEncontradoException(clienteId));
    }

    @Override
    public Pagina<Cliente> listar(int pagina, int tamano) {
        return repositorio.listar(pagina, tamano);
    }

    @Override
    public Cliente reemplazar(UUID clienteId, ComandoCliente comando) {
        Cliente cliente = obtener(clienteId);
        cambiarDatos(cliente, comando.datos());
        cliente.cambiarContrasena(cifrador.cifrar(comando.contrasena()));
        cliente.cambiarEstado(comando.estado());
        return guardarYAvisar(cliente);
    }

    @Override
    public Cliente actualizarParcialmente(UUID clienteId, CambiosCliente cambios) {
        Cliente cliente = obtener(clienteId);
        DatosPersona actuales = cliente.getDatos();
        cambiarDatos(cliente, new DatosPersona(
                Objects.requireNonNullElse(cambios.nombre(), actuales.nombre()),
                Objects.requireNonNullElse(cambios.genero(), actuales.genero()),
                Objects.requireNonNullElse(cambios.edad(), actuales.edad()),
                Objects.requireNonNullElse(cambios.identificacion(), actuales.identificacion()),
                Objects.requireNonNullElse(cambios.direccion(), actuales.direccion()),
                Objects.requireNonNullElse(cambios.telefono(), actuales.telefono())));
        if (cambios.contrasena() != null) {
            cliente.cambiarContrasena(cifrador.cifrar(cambios.contrasena()));
        }
        if (cambios.estado() != null) {
            cliente.cambiarEstado(cambios.estado());
        }
        return guardarYAvisar(cliente);
    }

    @Override
    public void desactivar(UUID clienteId) {
        Cliente cliente = obtener(clienteId);
        if (cliente.isEstado()) {
            cliente.cambiarEstado(false);
            guardarYAvisar(cliente);
        }
    }

    /** El cliente y su evento se guardan juntos o no se guarda nada (outbox). */
    private Cliente guardarYAvisar(Cliente cliente) {
        return transaccion.ejecutar(() -> {
            Cliente guardado = repositorio.guardar(cliente);
            eventos.clienteCambiado(guardado);
            return guardado;
        });
    }

    private void cambiarDatos(Cliente cliente, DatosPersona nuevos) {
        String identificacionAnterior = cliente.getIdentificacion();
        cliente.actualizarDatos(nuevos);
        if (!identificacionAnterior.equals(cliente.getIdentificacion())) {
            verificarIdentificacionLibre(cliente.getIdentificacion());
        }
    }

    private void verificarIdentificacionLibre(String identificacion) {
        if (repositorio.existeIdentificacion(identificacion)) {
            throw new ClienteDuplicadoException();
        }
    }
}
