package com.banco.clientes.application.port.out;

import java.util.List;

public record Pagina<T>(List<T> contenido, int pagina, int tamano, long total) {
}
