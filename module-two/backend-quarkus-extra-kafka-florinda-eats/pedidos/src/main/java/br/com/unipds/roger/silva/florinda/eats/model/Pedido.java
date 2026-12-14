package br.com.unipds.roger.silva.florinda.eats.model;

import br.com.unipds.roger.silva.florinda.eats.model.enuns.StatusPedido;
import io.quarkus.hibernate.reactive.panache.PanacheEntity;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;

import java.time.LocalDateTime;
import java.util.List;

@Entity
public class Pedido extends PanacheEntity {
    public LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    public StatusPedido status;

    @Embedded
    public Cliente cliente;

    @OneToMany(mappedBy = "pedido")
    public List<ItemPedido> itensPedido;

    @Override
    public String toString() {
        return "Pedido{" +
                "id=" + id +
                ", status=" + status +
                '}';
    }
}
