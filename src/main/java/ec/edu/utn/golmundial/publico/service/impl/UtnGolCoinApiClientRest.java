package ec.edu.utn.golmundial.publico.service.impl;

import ec.edu.utn.golmundial.publico.dto.PrediccionRequest;
import ec.edu.utn.golmundial.publico.model.Billetera;
import ec.edu.utn.golmundial.publico.model.Prediccion;
import ec.edu.utn.golmundial.publico.model.RankingItem;
import ec.edu.utn.golmundial.publico.service.UtnGolCoinApiClient;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * Implementacion real: invoca el Servicio UTNGolCoin (.NET / ASP.NET Core Web API
 * o Jakarta EE, segun lo que decida el equipo) mediante Jakarta REST Client.
 *
 * Endpoints esperados:
 *   GET    /billeteras/{usuarioId}
 *   POST   /predicciones
 *   GET    /predicciones/usuario/{usuarioId}
 *   POST   /billeteras/{usuarioId}/bono-diario
 *   GET    /ranking
 */
public class UtnGolCoinApiClientRest implements UtnGolCoinApiClient {

    private final Client client;
    private final String baseUrl;

    public UtnGolCoinApiClientRest(Client client, String baseUrl) {
        this.client = client;
        this.baseUrl = baseUrl;
    }

    private WebTarget target(String path) {
        return client.target(baseUrl).path(path);
    }

    @Override
    public Billetera obtenerBilletera(Long usuarioId) {
        return target("/billeteras/" + usuarioId).request(MediaType.APPLICATION_JSON)
                .get(Billetera.class);
    }

    @Override
    public Prediccion registrarPrediccion(PrediccionRequest request) {
        try (Response resp = target("/predicciones")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(request, MediaType.APPLICATION_JSON))) {
            if (resp.getStatus() == 409 || resp.getStatus() == 422) {
                String mensaje = resp.readEntity(String.class);
                throw new IllegalStateException(mensaje);
            }
            if (resp.getStatus() >= 400) {
                throw new RuntimeException("No se pudo registrar la prediccion. Codigo HTTP: " + resp.getStatus());
            }
            return resp.readEntity(Prediccion.class);
        }
    }

    @Override
    public List<Prediccion> obtenerPrediccionesUsuario(Long usuarioId) {
        return target("/predicciones/usuario/" + usuarioId).request(MediaType.APPLICATION_JSON)
                .get(new GenericType<List<Prediccion>>() {});
    }

    @Override
    public boolean reclamarBonoDiarioSiCorresponde(Long usuarioId) {
        try (Response resp = target("/billeteras/" + usuarioId + "/bono-diario")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(null))) {
            return resp.getStatus() == 200;
        }
    }

    @Override
    public List<RankingItem> obtenerRanking() {
        return target("/ranking").request(MediaType.APPLICATION_JSON)
                .get(new GenericType<List<RankingItem>>() {});
    }
}
