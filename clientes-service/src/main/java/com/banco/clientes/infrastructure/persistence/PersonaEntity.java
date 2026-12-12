package com.banco.clientes.infrastructure.persistence;

import com.banco.clientes.domain.model.DatosPersona;
import com.banco.clientes.domain.model.Genero;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "persona")
@Inheritance(strategy = InheritanceType.JOINED)
public class PersonaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Genero genero;

    @Column(nullable = false)
    private int edad;

    @Column(nullable = false, unique = true, length = 20)
    private String identificacion;

    @Column(nullable = false, length = 200)
    private String direccion;

    @Column(nullable = false, length = 20)
    private String telefono;

    protected PersonaEntity() {
    }

    PersonaEntity(Long id, Long version) {
        this.id = id;
        this.version = version;
    }

    void copiarDatos(DatosPersona datos) {
        this.nombre = datos.nombre();
        this.genero = datos.genero();
        this.edad = datos.edad();
        this.identificacion = datos.identificacion();
        this.direccion = datos.direccion();
        this.telefono = datos.telefono();
    }

    DatosPersona datos() {
        return new DatosPersona(nombre, genero, edad, identificacion, direccion, telefono);
    }

    Long getId() {
        return id;
    }

    Long getVersion() {
        return version;
    }
}
