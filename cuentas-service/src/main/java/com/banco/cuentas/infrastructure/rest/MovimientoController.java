package com.banco.cuentas.infrastructure.rest;

import com.banco.cuentas.application.port.in.GestionarMovimientos;
import com.banco.cuentas.application.port.out.Pagina;
import com.banco.cuentas.domain.model.Movimiento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/movimientos")
public class MovimientoController {

    private final GestionarMovimientos movimientos;

    public MovimientoController(GestionarMovimientos movimientos) {
        this.movimientos = movimientos;
    }

    @PostMapping
    public ResponseEntity<MovimientoResponse> registrar(
            @Valid @RequestBody MovimientoRequest request) {
        Movimiento creado = movimientos.registrar(
                request.numeroCuenta(), request.valor(), request.fecha());
        URI ubicacion = URI.create("/api/movimientos/" + creado.getMovimientoId());
        return ResponseEntity.created(ubicacion).body(MovimientoResponse.de(creado));
    }

    @GetMapping
    public Pagina<MovimientoResponse> listar(
            @RequestParam String numeroCuenta,
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int pagina,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamano,
            Authentication autenticacion) {
        Pagina<Movimiento> resultado = movimientos.listar(
                numeroCuenta, SolicitanteActual.de(autenticacion), pagina, tamano);
        return new Pagina<>(
                resultado.contenido().stream().map(MovimientoResponse::de).toList(),
                resultado.pagina(), resultado.tamano(), resultado.total());
    }

    @GetMapping("/{movimientoId}")
    public MovimientoResponse obtener(
            @PathVariable UUID movimientoId, Authentication autenticacion) {
        return MovimientoResponse.de(
                movimientos.obtener(movimientoId, SolicitanteActual.de(autenticacion)));
    }

    @PutMapping("/{movimientoId}")
    public MovimientoResponse corregir(
            @PathVariable UUID movimientoId, @Valid @RequestBody CorreccionRequest request) {
        return MovimientoResponse.de(movimientos.corregir(movimientoId, request.valor()));
    }
}
