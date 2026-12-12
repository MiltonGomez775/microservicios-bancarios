package com.banco.clientes.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.banco.clientes.application.port.out.ClienteRepository;
import com.banco.clientes.application.port.out.EmisorToken;
import com.banco.clientes.application.port.out.Token;
import com.banco.clientes.application.service.AutenticacionService;
import com.banco.clientes.domain.exception.AccesoBloqueadoException;
import com.banco.clientes.domain.exception.CredencialesInvalidasException;
import com.banco.clientes.domain.model.Cliente;
import com.banco.clientes.domain.model.DatosPersona;
import com.banco.clientes.domain.model.Genero;
import com.banco.clientes.infrastructure.security.ControlIntentosEnMemoria;
import java.time.Clock;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AutenticacionServiceTest {

    private final ClienteRepository repositorio = mock(ClienteRepository.class);
    private final EmisorToken emisor = (sujeto, rol) -> new Token(rol + ":" + sujeto, 900);
    private final AutenticacionService servicio = new AutenticacionService(
            repositorio, new CifradorFalso(), emisor,
            new ControlIntentosEnMemoria(Clock.systemUTC()), "admin", "Admin#Test1");

    private final DatosPersona datos = new DatosPersona(
            "Juan Osorio", Genero.MASCULINO, 28, "1710034065", "Quito", "098874587");

    private Cliente registrar(boolean activo) {
        Cliente cliente = Cliente.nuevo(datos, "cifrada:1245", activo);
        when(repositorio.buscarPorIdentificacion("1710034065")).thenReturn(Optional.of(cliente));
        return cliente;
    }

    @Test
    void elAdministradorRecibeSuRol() {
        assertThat(servicio.iniciarSesion("admin", "Admin#Test1").valor()).isEqualTo("ADMIN:admin");
    }

    @Test
    void elClienteActivoRecibeUnTokenConSuClienteId() {
        Cliente cliente = registrar(true);

        assertThat(servicio.iniciarSesion("1710034065", "1245").valor())
                .isEqualTo("CLIENTE:" + cliente.getClienteId());
    }

    @Test
    void elClienteInactivoNoPuedeEntrar() {
        registrar(false);

        assertThatThrownBy(() -> servicio.iniciarSesion("1710034065", "1245"))
                .isInstanceOf(CredencialesInvalidasException.class);
    }

    @Test
    void bloqueaTrasCincoFallosAunqueLuegoLaClaveSeaCorrecta() {
        for (int intento = 0; intento < 5; intento++) {
            assertThatThrownBy(() -> servicio.iniciarSesion("admin", "mala"))
                    .isInstanceOf(CredencialesInvalidasException.class);
        }

        assertThatThrownBy(() -> servicio.iniciarSesion("admin", "Admin#Test1"))
                .isInstanceOf(AccesoBloqueadoException.class);
    }
}
