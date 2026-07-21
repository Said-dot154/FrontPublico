package ec.edu.utn.golmundial.publico.bean;

import ec.edu.utn.golmundial.publico.dto.PartidoDTO;
import ec.edu.utn.golmundial.publico.model.Grupo;
import ec.edu.utn.golmundial.publico.model.Partido;
import ec.edu.utn.golmundial.publico.service.ApiNoDisponibleException;
import ec.edu.utn.golmundial.publico.service.EstadisticasApiClient;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Calendario completo del torneo (RF04) con filtro por fase y por grupo (RF09),
 * y detalle de estado/marcador de cada partido (RF08).
 *
 * <p>Consume la API REST via {@link EstadisticasApiClient} (inyectado por CDI).
 * Si la API no esta disponible, aplica <strong>Degradacion Controlada</strong>:
 * muestra un mensaje de advertencia y tablas vacias.</p>
 */
@Named("calendarioBean")
@ViewScoped
public class CalendarioBean implements Serializable {

    private static final Logger LOG = Logger.getLogger(CalendarioBean.class.getName());

    @Inject
    private EstadisticasApiClient estadisticasApiClient;

    private List<Partido> todosLosPartidos;
    private List<Partido> partidosFiltrados;
    private List<Grupo> grupos;

    /** Lista simplificada de DTOs para la vista index.xhtml (mapeada desde Partido) */
    private List<PartidoDTO> partidosDTO;

    private Partido.Fase faseSeleccionada;
    private String grupoSeleccionadoId;

    @PostConstruct
    public void inicializar() {
        try {
            todosLosPartidos = estadisticasApiClient.obtenerCalendario();
            grupos = estadisticasApiClient.obtenerGrupos();
            partidosFiltrados = todosLosPartidos;

            // Mapear los primeros 6 partidos de la API a PartidoDTO para la vista index.xhtml
            partidosDTO = new ArrayList<>();
            int limite = Math.min(todosLosPartidos.size(), 6);
            for (int i = 0; i < limite; i++) {
                partidosDTO.add(convertirAPartidoDTO(todosLosPartidos.get(i)));
            }

        } catch (ApiNoDisponibleException e) {
            LOG.log(Level.WARNING, "API de estadisticas no disponible al cargar calendario", e);
            todosLosPartidos = Collections.emptyList();
            partidosFiltrados = Collections.emptyList();
            grupos = Collections.emptyList();
            partidosDTO = Collections.emptyList();
            agregarMensajeError("El servicio de estadisticas no esta disponible temporalmente. "
                    + "Se mostraran los datos cuando el servicio vuelva a estar en linea.");
        }
    }

    /**
     * Convierte un modelo {@link Partido} completo a un {@link PartidoDTO} simplificado.
     */
    private PartidoDTO convertirAPartidoDTO(Partido p) {
        String equipoLocal = p.getLocal() != null ? p.getLocal().getNombre() : "Por definir";
        String equipoVisitante = p.getVisitante() != null ? p.getVisitante().getNombre() : "Por definir";

        String marcador;
        if (p.getEstado() == Partido.EstadoPartido.FINALIZADO
                || p.getEstado() == Partido.EstadoPartido.EN_JUEGO) {
            int gl = p.getGolesLocal() != null ? p.getGolesLocal() : 0;
            int gv = p.getGolesVisitante() != null ? p.getGolesVisitante() : 0;
            marcador = gl + " - " + gv;
        } else {
            marcador = "VS";
        }

        String estado = p.getEstado() != null ? p.getEstado().name() : "PROGRAMADO";

        Long id;
        try {
            id = p.getId() != null ? Long.parseLong(p.getId()) : 0L;
        } catch (NumberFormatException e) {
            id = 0L;
        }

        return new PartidoDTO(id, equipoLocal, equipoVisitante, p.getFechaHora(), marcador, estado);
    }

    public void filtrar() {
        partidosFiltrados = todosLosPartidos.stream()
                .filter(p -> faseSeleccionada == null || p.getFase() == faseSeleccionada)
                .filter(p -> grupoSeleccionadoId == null || grupoSeleccionadoId.equals(p.getGrupoId()))
                .toList();
    }

    public void limpiarFiltros() {
        faseSeleccionada = null;
        grupoSeleccionadoId = null;
        partidosFiltrados = todosLosPartidos;
    }

    private void agregarMensajeError(String detalle) {
        FacesContext fc = FacesContext.getCurrentInstance();
        if (fc != null) {
            fc.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_WARN, "⚠ Servicio no disponible", detalle));
        }
    }

    // ===== Getters =====

    public Partido.Fase[] getFasesDisponibles() {
        return Partido.Fase.values();
    }

    public List<Grupo> getGrupos() {
        return grupos;
    }

    public List<Partido> getPartidosFiltrados() {
        return partidosFiltrados;
    }

    public List<PartidoDTO> getPartidosDTO() {
        return partidosDTO;
    }

    public Partido.Fase getFaseSeleccionada() {
        return faseSeleccionada;
    }

    public void setFaseSeleccionada(Partido.Fase faseSeleccionada) {
        this.faseSeleccionada = faseSeleccionada;
    }

    public String getGrupoSeleccionadoId() {
        return grupoSeleccionadoId;
    }

    public void setGrupoSeleccionadoId(String grupoSeleccionadoId) {
        this.grupoSeleccionadoId = grupoSeleccionadoId;
    }
}
