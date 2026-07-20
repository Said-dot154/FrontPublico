package ec.edu.utn.golmundial.publico.bean;

import ec.edu.utn.golmundial.publico.dto.PartidoDTO;
import ec.edu.utn.golmundial.publico.model.Grupo;
import ec.edu.utn.golmundial.publico.model.Partido;
import ec.edu.utn.golmundial.publico.service.EstadisticasApiClient;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Calendario completo del torneo (RF04) con filtro por fase y por grupo (RF09),
 * y detalle de estado/marcador de cada partido (RF08).
 *
 * <p>Fase de mocking: {@code @PostConstruct} inicializa tanto la lista
 * completa de {@link Partido} (vía el mock del servicio) como una lista
 * reducida de {@link PartidoDTO} con 3 partidos simulados del Mundial.</p>
 */
@Named("calendarioBean")
@ViewScoped
public class CalendarioBean implements Serializable {

    @Inject
    private EstadisticasApiClient estadisticasApiClient;

    private List<Partido> todosLosPartidos;
    private List<Partido> partidosFiltrados;
    private List<Grupo> grupos;

    /** Lista simplificada de DTOs para la vista index.xhtml */
    private List<PartidoDTO> partidosDTO;

    private Partido.Fase faseSeleccionada;
    private String grupoSeleccionadoId;

    @PostConstruct
    public void inicializar() {
        todosLosPartidos = estadisticasApiClient.obtenerCalendario();
        grupos = estadisticasApiClient.obtenerGrupos();
        partidosFiltrados = todosLosPartidos;

        // Datos mock simplificados (PartidoDTO) — 3 partidos del Mundial 2026
        partidosDTO = new ArrayList<>();
        partidosDTO.add(new PartidoDTO(
                1L, "México", "Estados Unidos",
                LocalDateTime.of(2026, 6, 11, 18, 0),
                "2 - 1", "FINALIZADO"));
        partidosDTO.add(new PartidoDTO(
                2L, "Argentina", "Brasil",
                LocalDateTime.of(2026, 6, 12, 15, 0),
                "VS", "PROGRAMADO"));
        partidosDTO.add(new PartidoDTO(
                3L, "Francia", "España",
                LocalDateTime.of(2026, 6, 13, 21, 0),
                "1 - 1", "EN_JUEGO"));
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
