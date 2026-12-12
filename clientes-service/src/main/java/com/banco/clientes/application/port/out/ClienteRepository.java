package com.banco.clientes.application.port.out;

import com.banco.clientes.domain.model.Cliente;
import java.util.Optional;
import java.util.UUID;

public interface ClienteRepository {

    Cliente guardar(Cliente cliente);

    Optional<Cliente> buscarPorClienteId(UUID clienteId);

    Pagina<Cliente> listar(int pagina, int tamano);

    boolean existeIdentificacion(String identificacion);

    Optional<Cliente> buscarPorIdentificacion(String identificacion);
}
