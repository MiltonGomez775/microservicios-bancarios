package com.banco.cuentas.infrastructure.rest;

import com.banco.cuentas.application.port.in.GestionarCuentas;
import com.banco.cuentas.application.port.out.Pagina;
import com.banco.cuentas.domain.model.Cuenta;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cuentas")
public class CuentaController {

    private final GestionarCuentas cuentas;

    public CuentaController(GestionarCuentas cuentas) {
        this.cuentas = cuentas;
    }

    @PostMapping
    public ResponseEntity<CuentaResponse> crear(@Valid @RequestBody CuentaRequest request) {
        Cuenta creada = cuentas.crear(request.numeroCuenta(), request.clienteId(), request.tipo(),
                request.saldoInicial(), request.estado());
        URI ubicacion = URI.create("/api/cuentas/" + creada.getNumeroCuenta());
        return ResponseEntity.created(ubicacion).body(CuentaResponse.de(creada));
    }

    @GetMapping
    public Pagina<CuentaResponse> listar(
            @RequestParam(required = false) UUID clienteId,
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int pagina,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamano,
            Authentication autenticacion) {
        Pagina<Cuenta> resultado = cuentas.listar(
                clienteId, SolicitanteActual.de(autenticacion), pagina, tamano);
        return new Pagina<>(
                resultado.contenido().stream().map(CuentaResponse::de).toList(),
                resultado.pagina(), resultado.tamano(), resultado.total());
    }

    @GetMapping("/{numeroCuenta}")
    public CuentaResponse obtener(
            @PathVariable String numeroCuenta, Authentication autenticacion) {
        return CuentaResponse.de(
                cuentas.obtener(numeroCuenta, SolicitanteActual.de(autenticacion)));
    }

    @PutMapping("/{numeroCuenta}")
    public CuentaResponse reemplazar(
            @PathVariable String numeroCuenta, @Valid @RequestBody CuentaPutRequest request) {
        return CuentaResponse.de(
                cuentas.actualizar(numeroCuenta, request.tipo(), request.estado()));
    }

    @PatchMapping("/{numeroCuenta}")
    public CuentaResponse actualizar(
            @PathVariable String numeroCuenta, @Valid @RequestBody CuentaPatchRequest request) {
        return CuentaResponse.de(
                cuentas.actualizar(numeroCuenta, request.tipo(), request.estado()));
    }
}
