package com.banco.clientes.application.port.in;

import com.banco.clientes.application.port.out.Pagina;
import com.banco.clientes.domain.model.Cliente;
import java.util.UUID;

public interface GestionarClientes {

    Cliente crear(ComandoCliente comando);

    Cliente obtener(UUID clienteId);

    Pagina<Cliente> listar(int pagina, int tamano);

    Cliente reemplazar(UUID clienteId, ComandoCliente comando);

    Cliente actualizarParcialmente(UUID clienteId, CambiosCliente cambios);

    /** Borrado lógico: el cliente queda con estado inactivo. */
    void desactivar(UUID clienteId);
}
