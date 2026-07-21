package ec.edu.utn.golmundial.publico.service.impl;

import ec.edu.utn.golmundial.publico.dto.AuthResponse;
import ec.edu.utn.golmundial.publico.dto.LoginRequest;
import ec.edu.utn.golmundial.publico.dto.RegistroRequest;
import ec.edu.utn.golmundial.publico.model.Grupo;
import ec.edu.utn.golmundial.publico.model.Partido;
import ec.edu.utn.golmundial.publico.model.PosicionTabla;
import ec.edu.utn.golmundial.publico.model.Seleccion;
import ec.edu.utn.golmundial.publico.service.ApiNoDisponibleException;
import ec.edu.utn.golmundial.publico.service.EstadisticasApiClient;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementacion real: invoca el Servicio de Estadisticas (API REST .NET)
 * mediante el Jakarta REST Client. Se activa cuando api.modoMock=false.
 *
 * <p><strong>Degradacion Controlada:</strong> cada metodo envuelve la llamada
 * HTTP en un bloque try-catch. Si la API no responde:</p>
 * <ul>
 *   <li>Metodos que retornan listas → registran el error y devuelven lista vacia.</li>
 *   <li>Metodos que retornan objetos individuales → lanzan {@link ApiNoDisponibleException}
 *       para que el Bean muestre un FacesMessage de error al usuario.</li>
 * </ul>
 *
 * Endpoints esperados (API .NET):
 *   POST   /Auth/login
 *   POST   /Auth/register
 *   GET    /Partidos
 *   GET    /Partidos/grupo/{grupoId}
 *   GET    /Partidos/{id}
 *   GET    /grupos
 *   GET    /grupos/{grupoId}/posiciones
 *   GET    /selecciones
 *   GET    /selecciones/{id}
 */
public class EstadisticasApiClientRest implements EstadisticasApiClient {

    private static final Logger LOG = Logger.getLogger(EstadisticasApiClientRest.class.getName());

    private final Client client;
    private final String baseUrl;

    public EstadisticasApiClientRest(Client client, String baseUrl) {
        this.client = client;
        this.baseUrl = baseUrl;
    }

    private WebTarget target(String path) {
        return client.target(baseUrl).path(path);
    }

    // ======================== AUTENTICACION ========================

    @Override
    public AuthResponse login(LoginRequest request) {
        try (Response resp = target("/Auth/login")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(request, MediaType.APPLICATION_JSON))) {
            validar(resp, "iniciar sesion");
            return resp.readEntity(AuthResponse.class);
        } catch (ProcessingException | WebApplicationException e) {
            LOG.log(Level.SEVERE, "Error al iniciar sesion contra la API REST", e);
            throw new ApiNoDisponibleException("autenticacion", e);
        }
    }

    @Override
    public AuthResponse registrar(RegistroRequest request) {
        try (Response resp = target("/Auth/register")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(request, MediaType.APPLICATION_JSON))) {
            validar(resp, "registrar el usuario");
            return resp.readEntity(AuthResponse.class);
        } catch (ProcessingException | WebApplicationException e) {
            LOG.log(Level.SEVERE, "Error al registrar usuario contra la API REST", e);
            throw new ApiNoDisponibleException("registro", e);
        }
    }

    // ======================== CALENDARIO ========================

    @Override
    public List<Partido> obtenerCalendario() {
        try {
            return target("/Partidos").request(MediaType.APPLICATION_JSON)
                    .get(new GenericType<List<Partido>>() {});
        } catch (ProcessingException | WebApplicationException e) {
            LOG.log(Level.WARNING, "API no disponible: GET /Partidos — retornando lista vacia", e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<Partido> obtenerCalendarioPorGrupo(String grupoId) {
        try {
            return target("/Partidos/grupo/" + grupoId).request(MediaType.APPLICATION_JSON)
                    .get(new GenericType<List<Partido>>() {});
        } catch (ProcessingException | WebApplicationException e) {
            LOG.log(Level.WARNING, "API no disponible: GET /Partidos/grupo/{0} — retornando lista vacia",
                    new Object[]{grupoId});
            return Collections.emptyList();
        }
    }

    @Override
    public Partido obtenerPartido(Long partidoId) {
        try {
            return target("/Partidos/" + partidoId).request(MediaType.APPLICATION_JSON)
                    .get(Partido.class);
        } catch (ProcessingException | WebApplicationException e) {
            LOG.log(Level.SEVERE, "Error al obtener partido " + partidoId, e);
            throw new ApiNoDisponibleException("estadisticas", e);
        }
    }

    // ======================== GRUPOS Y POSICIONES ========================

    @Override
    public List<Grupo> obtenerGrupos() {
        try {
            return target("/grupos").request(MediaType.APPLICATION_JSON)
                    .get(new GenericType<List<Grupo>>() {});
        } catch (ProcessingException | WebApplicationException e) {
            LOG.log(Level.WARNING, "API no disponible: GET /grupos — retornando lista vacia", e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<PosicionTabla> obtenerPosiciones(String grupoId) {
        try {
            return target("/grupos/" + grupoId + "/posiciones").request(MediaType.APPLICATION_JSON)
                    .get(new GenericType<List<PosicionTabla>>() {});
        } catch (ProcessingException | WebApplicationException e) {
            LOG.log(Level.WARNING, "API no disponible: GET /grupos/{0}/posiciones — retornando lista vacia",
                    new Object[]{grupoId});
            return Collections.emptyList();
        }
    }

    // ======================== SELECCIONES ========================

    @Override
    public List<Seleccion> obtenerSelecciones() {
        try {
            return target("/selecciones").request(MediaType.APPLICATION_JSON)
                    .get(new GenericType<List<Seleccion>>() {});
        } catch (ProcessingException | WebApplicationException e) {
            LOG.log(Level.WARNING, "API no disponible: GET /selecciones — retornando lista vacia", e);
            return Collections.emptyList();
        }
    }

    @Override
    public Seleccion obtenerEstadisticasSeleccion(Long seleccionId) {
        try {
            return target("/selecciones/" + seleccionId).request(MediaType.APPLICATION_JSON)
                    .get(Seleccion.class);
        } catch (ProcessingException | WebApplicationException e) {
            LOG.log(Level.SEVERE, "Error al obtener seleccion " + seleccionId, e);
            throw new ApiNoDisponibleException("estadisticas", e);
        }
    }

    // ======================== VALIDACION ========================

    private void validar(Response resp, String accion) {
        if (resp.getStatus() >= 400) {
            String cuerpo = resp.readEntity(String.class);
            LOG.log(Level.SEVERE, "Error HTTP {0} al {1}: {2}",
                    new Object[]{resp.getStatus(), accion, cuerpo});
            throw new WebApplicationException(
                    "No se pudo " + accion + ". Codigo HTTP: " + resp.getStatus(), resp.getStatus());
        }
    }
}
