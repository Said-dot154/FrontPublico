package ec.edu.utn.golmundial.publico.service.impl;

import ec.edu.utn.golmundial.publico.dto.AuthResponse;
import ec.edu.utn.golmundial.publico.dto.LoginRequest;
import ec.edu.utn.golmundial.publico.dto.RegistroRequest;
import ec.edu.utn.golmundial.publico.model.Grupo;
import ec.edu.utn.golmundial.publico.model.Partido;
import ec.edu.utn.golmundial.publico.model.PosicionTabla;
import ec.edu.utn.golmundial.publico.model.Seleccion;
import ec.edu.utn.golmundial.publico.service.EstadisticasApiClient;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * Implementacion real: invoca el Servicio de Estadisticas (Jakarta EE / JAX-RS)
 * mediante el Jakarta REST Client. Se activa cuando api.modoMock=false.
 *
 * Endpoints esperados (a coordinar con el equipo de backend):
 *   POST   /auth/login
 *   POST   /auth/registro
 *   GET    /partidos
 *   GET    /partidos/grupo/{grupoId}
 *   GET    /partidos/{id}
 *   GET    /grupos
 *   GET    /grupos/{grupoId}/posiciones
 *   GET    /selecciones
 *   GET    /selecciones/{id}
 */
public class EstadisticasApiClientRest implements EstadisticasApiClient {

    private final Client client;
    private final String baseUrl;

    public EstadisticasApiClientRest(Client client, String baseUrl) {
        this.client = client;
        this.baseUrl = baseUrl;
    }

    private WebTarget target(String path) {
        return client.target(baseUrl).path(path);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        try (Response resp = target("/Auth/login")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(request, MediaType.APPLICATION_JSON))) {
            validar(resp, "iniciar sesion");
            return resp.readEntity(AuthResponse.class);
        }
    }

    @Override
    public AuthResponse registrar(RegistroRequest request) {
        try (Response resp = target("/Auth/register")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(request, MediaType.APPLICATION_JSON))) {
            validar(resp, "registrar el usuario");
            return resp.readEntity(AuthResponse.class);
        }
    }

    @Override
    public List<Partido> obtenerCalendario() {
        return target("/Partidos").request(MediaType.APPLICATION_JSON)
                .get(new GenericType<List<Partido>>() {});
    }

    @Override
    public List<Partido> obtenerCalendarioPorGrupo(String grupoId) {
        return target("/Partidos/grupo/" + grupoId).request(MediaType.APPLICATION_JSON)
                .get(new GenericType<List<Partido>>() {});
    }

    @Override
    public Partido obtenerPartido(Long partidoId) {
        return target("/partidos/" + partidoId).request(MediaType.APPLICATION_JSON)
                .get(Partido.class);
    }

    @Override
    public List<Grupo> obtenerGrupos() {
        return target("/grupos").request(MediaType.APPLICATION_JSON)
                .get(new GenericType<List<Grupo>>() {});
    }

    @Override
    public List<PosicionTabla> obtenerPosiciones(String grupoId) {
        return target("/grupos/" + grupoId + "/posiciones").request(MediaType.APPLICATION_JSON)
                .get(new GenericType<List<PosicionTabla>>() {});
    }

    @Override
    public List<Seleccion> obtenerSelecciones() {
        return target("/selecciones").request(MediaType.APPLICATION_JSON)
                .get(new GenericType<List<Seleccion>>() {});
    }

    @Override
    public Seleccion obtenerEstadisticasSeleccion(Long seleccionId) {
        return target("/selecciones/" + seleccionId).request(MediaType.APPLICATION_JSON)
                .get(Seleccion.class);
    }

    private void validar(Response resp, String accion) {
        if (resp.getStatus() >= 400) {
            throw new RuntimeException("No se pudo " + accion + ". Codigo HTTP: " + resp.getStatus());
        }
    }
}
