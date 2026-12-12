package com.banco.clientes.infrastructure.persistence;

import com.banco.clientes.application.port.out.ClienteRepository;
import com.banco.clientes.application.port.out.Pagina;
import com.banco.clientes.domain.exception.ClienteDuplicadoException;
import com.banco.clientes.domain.exception.ConflictoConcurrenciaException;
import com.banco.clientes.domain.model.Cliente;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
public class ClienteRepositoryAdapter implements ClienteRepository {

    private final ClienteJpaRepository jpa;

    ClienteRepositoryAdapter(ClienteJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Cliente guardar(Cliente cliente) {
        try {
            return jpa.saveAndFlush(ClienteEntity.desde(cliente)).aDominio();
        } catch (OptimisticLockingFailureException error) {
            throw new ConflictoConcurrenciaException();
        } catch (DataIntegrityViolationException error) {
            // Dos altas simultáneas: decide la restricción única de la base.
            throw new ClienteDuplicadoException();
        }
    }

    @Override
    public Optional<Cliente> buscarPorClienteId(UUID clienteId) {
        return jpa.findByClienteId(clienteId).map(ClienteEntity::aDominio);
    }

    @Override
    public Pagina<Cliente> listar(int pagina, int tamano) {
        Page<ClienteEntity> resultado = jpa.findAll(PageRequest.of(pagina, tamano, Sort.by("id")));
        return new Pagina<>(
                resultado.map(ClienteEntity::aDominio).getContent(),
                pagina, tamano, resultado.getTotalElements());
    }

    @Override
    public boolean existeIdentificacion(String identificacion) {
        return jpa.existsByIdentificacion(identificacion);
    }

    @Override
    public Optional<Cliente> buscarPorIdentificacion(String identificacion) {
        return jpa.findByIdentificacion(identificacion).map(ClienteEntity::aDominio);
    }
}
