package com.banco.clientes.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.banco.clientes.application.port.in.CambiosCliente;
import com.banco.clientes.application.port.in.ComandoCliente;
import com.banco.clientes.application.port.out.CifradorContrasena;
import com.banco.clientes.application.port.out.ClienteRepository;
import com.banco.clientes.application.port.out.RegistroEventos;
import com.banco.clientes.application.port.out.Transaccion;
import com.banco.clientes.application.service.ClienteService;
import com.banco.clientes.domain.exception.ClienteDuplicadoException;
import com.banco.clientes.domain.exception.ClienteNoEncontradoException;
import com.banco.clientes.domain.model.Cliente;
import com.banco.clientes.domain.model.DatosPersona;
import com.banco.clientes.domain.model.Genero;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class ClienteServiceTest {

    private final ClienteRepository repositorio = mock(ClienteRepository.class);
    private final CifradorContrasena cifrador = new CifradorFalso();
    private final RegistroEventos eventos = mock(RegistroEventos.class);
    private final Transaccion directa = new Transaccion() {
        @Override
        public <T> T ejecutar(Supplier<T> bloque) {
            return bloque.get();
        }
    };
    private final ClienteService servicio =
            new ClienteService(repositorio, cifrador, eventos, directa);

    private final DatosPersona datos = new DatosPersona(
            "Juan Osorio", Genero.MASCULINO, 28, "1710034065", "13 de junio y equinoccial", "098874587");

    @Test
    void guardaLaContrasenaCifrada() {
        when(repositorio.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));

        Cliente creado = servicio.crear(new ComandoCliente(datos, "1245", true));

        assertThat(creado.getContrasenaCifrada()).isEqualTo("cifrada:1245");
        verify(eventos).clienteCambiado(creado);
    }

    @Test
    void noPermiteDosClientesConLaMismaIdentificacion() {
        when(repositorio.existeIdentificacion("1710034065")).thenReturn(true);

        assertThatThrownBy(() -> servicio.crear(new ComandoCliente(datos, "1245", true)))
                .isInstanceOf(ClienteDuplicadoException.class);
        verify(repositorio, never()).guardar(any());
    }

    @Test
    void laActualizacionParcialConservaLoNoEnviado() {
        Cliente existente = Cliente.nuevo(datos, "hash", true);
        when(repositorio.buscarPorClienteId(existente.getClienteId()))
                .thenReturn(Optional.of(existente));
        when(repositorio.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));

        Cliente actualizado = servicio.actualizarParcialmente(existente.getClienteId(),
                new CambiosCliente(null, null, null, null, "Nueva dirección", null, null, false));

        assertThat(actualizado.getDireccion()).isEqualTo("Nueva dirección");
        assertThat(actualizado.isEstado()).isFalse();
        assertThat(actualizado.getNombre()).isEqualTo("Juan Osorio");
        assertThat(actualizado.getContrasenaCifrada()).isEqualTo("hash");
    }

    @Test
    void informaCuandoElClienteNoExiste() {
        UUID desconocido = UUID.randomUUID();
        when(repositorio.buscarPorClienteId(desconocido)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicio.obtener(desconocido))
                .isInstanceOf(ClienteNoEncontradoException.class);
    }

    @Test
    void desactivarNoBorraElClienteSoloCambiaSuEstado() {
        Cliente existente = Cliente.nuevo(datos, "hash", true);
        when(repositorio.buscarPorClienteId(existente.getClienteId()))
                .thenReturn(Optional.of(existente));

        servicio.desactivar(existente.getClienteId());

        assertThat(existente.isEstado()).isFalse();
        verify(repositorio).guardar(existente);
    }
}
