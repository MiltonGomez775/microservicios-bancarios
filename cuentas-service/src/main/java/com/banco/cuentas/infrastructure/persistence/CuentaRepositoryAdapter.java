package com.banco.cuentas.infrastructure.persistence;

import com.banco.cuentas.application.port.out.CuentaRepository;
import com.banco.cuentas.application.port.out.Pagina;
import com.banco.cuentas.domain.exception.ConflictoConcurrenciaException;
import com.banco.cuentas.domain.exception.CuentaDuplicadaException;
import com.banco.cuentas.domain.model.Cuenta;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
public class CuentaRepositoryAdapter implements CuentaRepository {

    private final CuentaJpaRepository jpa;

    CuentaRepositoryAdapter(CuentaJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Cuenta guardar(Cuenta cuenta) {
        try {
            return jpa.saveAndFlush(CuentaEntity.desde(cuenta)).aDominio();
        } catch (OptimisticLockingFailureException error) {
            throw new ConflictoConcurrenciaException();
        } catch (DataIntegrityViolationException error) {
            if (cuenta.getId() == null) {
                throw new CuentaDuplicadaException();
            }
            throw error;
        }
    }

    @Override
    public Optional<Cuenta> buscar(String numeroCuenta) {
        return jpa.findByNumeroCuenta(numeroCuenta).map(CuentaEntity::aDominio);
    }

    @Override
    public Optional<Cuenta> buscarParaActualizar(String numeroCuenta) {
        return jpa.bloquear(numeroCuenta).map(CuentaEntity::aDominio);
    }

    @Override
    public List<Cuenta> deCliente(UUID clienteId) {
        return jpa.findByClienteIdOrderById(clienteId).stream()
                .map(CuentaEntity::aDominio)
                .toList();
    }

    @Override
    public boolean existe(String numeroCuenta) {
        return jpa.existsByNumeroCuenta(numeroCuenta);
    }

    @Override
    public Pagina<Cuenta> listar(UUID clienteId, int pagina, int tamano) {
        PageRequest solicitud = PageRequest.of(pagina, tamano, Sort.by("id"));
        Page<CuentaEntity> resultado = clienteId == null
                ? jpa.findAll(solicitud)
                : jpa.findByClienteId(clienteId, solicitud);
        return new Pagina<>(
                resultado.map(CuentaEntity::aDominio).getContent(),
                pagina, tamano, resultado.getTotalElements());
    }
}
