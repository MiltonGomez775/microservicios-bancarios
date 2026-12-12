package com.banco.cuentas.application.port.out;

import com.banco.cuentas.domain.model.ClienteReferencia;
import java.util.Optional;
import java.util.UUID;

public interface ClienteReferenciaRepository {

    Optional<ClienteReferencia> buscar(UUID clienteId);

    void guardar(ClienteReferencia cliente);
}
