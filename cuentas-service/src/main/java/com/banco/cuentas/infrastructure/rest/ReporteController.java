package com.banco.cuentas.infrastructure.rest;

import com.banco.cuentas.application.port.in.GenerarEstadoCuenta;
import com.banco.cuentas.domain.exception.DatoInvalidoException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final GenerarEstadoCuenta reportes;

    public ReporteController(GenerarEstadoCuenta reportes) {
        this.reportes = reportes;
    }

    /** {@code /api/reportes?fecha=2022-02-01,2022-02-28&cliente=<clienteId>} */
    @GetMapping
    public EstadoCuentaResponse estadoDeCuenta(
            @RequestParam String fecha, @RequestParam UUID cliente, Authentication autenticacion) {
        String[] rango = fecha.split(",", -1);
        if (rango.length != 2) {
            throw formatoInvalido();
        }
        return EstadoCuentaResponse.de(reportes.generar(cliente, dia(rango[0]), dia(rango[1]),
                SolicitanteActual.de(autenticacion)));
    }

    private static LocalDate dia(String texto) {
        try {
            return LocalDate.parse(texto.strip());
        } catch (DateTimeParseException error) {
            throw formatoInvalido();
        }
    }

    private static DatoInvalidoException formatoInvalido() {
        return new DatoInvalidoException(
                "El rango de fechas debe ser fecha=AAAA-MM-DD,AAAA-MM-DD");
    }
}
