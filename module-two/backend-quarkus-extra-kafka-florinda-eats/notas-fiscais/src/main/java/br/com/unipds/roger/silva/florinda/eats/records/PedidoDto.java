package br.com.unipds.roger.silva.florinda.eats.records;

import java.time.LocalDateTime;

public record PedidoDto(Long id, LocalDateTime dataHora, String status, ClienteDto cliente) {
}
