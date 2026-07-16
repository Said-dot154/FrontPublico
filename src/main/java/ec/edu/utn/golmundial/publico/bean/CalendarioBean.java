package ec.edu.utn.golmundial.publico.bean;

import ec.edu.utn.golmundial.publico.model.Grupo;
import ec.edu.utn.golmundial.publico.model.Partido;
import ec.edu.utn.golmundial.publico.service.EstadisticasApiClient;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;

/**
 * Calendario completo del torneo (RF04) con filtro por fase y por grupo (RF09),
 * y detalle de estado/marcador de cada partido (RF08).
 */
@Named("calendarioBean")
@ViewScoped
public class CalendarioBean implements Serializable {

    @Inject
    private EstadisticasApiClient estadisticasApiClient;

    private List<Partido> todosLosPartidos;
    private List<Partido> partidosFiltrados;
    private List<Grupo> grupos;

    private Partido.Fase faseSeleccionada;
    private String grupoSeleccionadoId;

    @PostConstruct
    public void inicializar() {
        todosLosPartidos = estadisticasApiClient.obtenerCalendario();
        grupos = estadisticasApiClient.obtenerGrupos();
        partidosFiltrados = todosLosPartidos;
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
