package com.banco.clientes.infrastructure.persistence;

import com.banco.clientes.application.port.out.Transaccion;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class TransaccionSpring implements Transaccion {

    private final TransactionTemplate plantilla;

    TransaccionSpring(PlatformTransactionManager gestor) {
        this.plantilla = new TransactionTemplate(gestor);
    }

    @Override
    public <T> T ejecutar(Supplier<T> bloque) {
        return plantilla.execute(estado -> bloque.get());
    }
}
