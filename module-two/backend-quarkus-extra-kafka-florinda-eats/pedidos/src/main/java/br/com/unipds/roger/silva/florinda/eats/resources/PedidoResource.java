package br.com.unipds.roger.silva.florinda.eats.resources;

import br.com.unipds.roger.silva.florinda.eats.model.Pedido;
import io.quarkus.hibernate.reactive.panache.common.WithSession;
import io.quarkus.panache.common.Parameters;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

import java.util.List;

@Path("/pedidos")
public class PedidoResource {
    @GET
    @WithSession
    public Uni<List<Pedido>> lista() {
        return Pedido.find("SELECT DISTINCT p FROM Pedido p LEFT JOIN FETCH p.itensPedido").list();
    }

    @GET
    @Path("/{id}")
    @WithSession
    public Uni<Pedido> porId(Long id) {
        return Pedido.find("FROM Pedido p LEFT JOIN FETCH p.itensPedido WHERE p.id = :id", Parameters.with("id", id))
                .firstResult();
    }
}
