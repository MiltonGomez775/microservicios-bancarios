package com.banco.clientes.infrastructure.rest;

import com.banco.clientes.application.port.in.GestionarClientes;
import com.banco.clientes.application.port.out.Pagina;
import com.banco.clientes.domain.model.Cliente;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/clientes")
public class ClienteController {

    private final GestionarClientes clientes;

    public ClienteController(GestionarClientes clientes) {
        this.clientes = clientes;
    }

    @PostMapping
    public ResponseEntity<ClienteResponse> crear(@Valid @RequestBody ClienteRequest request) {
        Cliente creado = clientes.crear(request.aComando());
        URI ubicacion = URI.create("/api/clientes/" + creado.getClienteId());
        return ResponseEntity.created(ubicacion).body(ClienteResponse.de(creado));
    }

    @GetMapping
    public Pagina<ClienteResponse> listar(
            @RequestParam(defaultValue = "0") @Min(0) @Max(100000) int pagina,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamano) {
        Pagina<Cliente> resultado = clientes.listar(pagina, tamano);
        return new Pagina<>(
                resultado.contenido().stream().map(ClienteResponse::de).toList(),
                resultado.pagina(), resultado.tamano(), resultado.total());
    }

    @GetMapping("/{clienteId}")
    public ClienteResponse obtener(@PathVariable UUID clienteId) {
        return ClienteResponse.de(clientes.obtener(clienteId));
    }

    @PutMapping("/{clienteId}")
    public ClienteResponse reemplazar(
            @PathVariable UUID clienteId, @Valid @RequestBody ClienteRequest request) {
        return ClienteResponse.de(clientes.reemplazar(clienteId, request.aComando()));
    }

    @PatchMapping("/{clienteId}")
    public ClienteResponse actualizar(
            @PathVariable UUID clienteId, @Valid @RequestBody ClientePatchRequest request) {
        return ClienteResponse.de(clientes.actualizarParcialmente(clienteId, request.aCambios()));
    }

    @DeleteMapping("/{clienteId}")
    public ResponseEntity<Void> desactivar(@PathVariable UUID clienteId) {
        clientes.desactivar(clienteId);
        return ResponseEntity.noContent().build();
    }
}
