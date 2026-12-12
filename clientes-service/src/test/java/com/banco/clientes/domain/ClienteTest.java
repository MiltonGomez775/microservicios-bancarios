package com.banco.clientes.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.banco.clientes.domain.exception.DatoInvalidoException;
import com.banco.clientes.domain.model.Cliente;
import com.banco.clientes.domain.model.DatosPersona;
import com.banco.clientes.domain.model.Genero;
import com.banco.clientes.domain.model.Persona;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ClienteTest {

    private final DatosPersona jose = new DatosPersona(
            "José Lema", Genero.MASCULINO, 35, "1710034065", "Otavalo sn y principal", "098254785");

    @Test
    @DisplayName("Un cliente nuevo hereda de persona y recibe un clienteId único")
    void creaCliente() {
        Cliente primero = Cliente.nuevo(jose, "hash", true);
        Cliente segundo = Cliente.nuevo(jose, "hash", true);

        assertThat(primero).isInstanceOf(Persona.class);
        assertThat(primero.getNombre()).isEqualTo("José Lema");
        assertThat(primero.isEstado()).isTrue();
        assertThat(primero.getClienteId()).isNotNull().isNotEqualTo(segundo.getClienteId());
    }

    @Test
    void rechazaEdadFueraDeRango() {
        DatosPersona datos = new DatosPersona(
                "Ana", Genero.FEMENINO, -1, "1710034065", "Quito", "098254785");

        assertThatThrownBy(() -> Cliente.nuevo(datos, "hash", true))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessageContaining("edad");
    }

    @Test
    void rechazaContrasenaVacia() {
        assertThatThrownBy(() -> Cliente.nuevo(jose, "  ", true))
                .isInstanceOf(DatoInvalidoException.class);
    }

    @Test
    void unaActualizacionInvalidaNoDejaElClienteAMedias() {
        Cliente cliente = Cliente.nuevo(jose, "hash", true);
        DatosPersona invalidos = new DatosPersona(
                "Otro nombre", Genero.MASCULINO, 40, "1710034065", "", "098254785");

        assertThatThrownBy(() -> cliente.actualizarDatos(invalidos))
                .isInstanceOf(DatoInvalidoException.class);
        assertThat(cliente.getNombre()).isEqualTo("José Lema");
    }
}
