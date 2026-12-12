package com.banco.cuentas.application.port.in;

import com.banco.cuentas.application.port.out.Pagina;
import com.banco.cuentas.domain.model.Cuenta;
import com.banco.cuentas.domain.model.TipoCuenta;
import java.math.BigDecimal;
import java.util.UUID;

public interface GestionarCuentas {

    Cuenta crear(String numeroCuenta, UUID clienteId, TipoCuenta tipo,
            BigDecimal saldoInicial, boolean estado);

    Cuenta obtener(String numeroCuenta, Solicitante solicitante);

    Pagina<Cuenta> listar(UUID clienteId, Solicitante solicitante, int pagina, int tamano);

    /** Cambia tipo y estado; un valor nulo significa "no cambiar". */
    Cuenta actualizar(String numeroCuenta, TipoCuenta tipo, Boolean estado);
}
