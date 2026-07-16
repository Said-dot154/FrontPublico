package ec.edu.utn.golmundial.publico.bean;

import ec.edu.utn.golmundial.publico.model.Grupo;
import ec.edu.utn.golmundial.publico.model.PosicionTabla;
import ec.edu.utn.golmundial.publico.service.EstadisticasApiClient;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;

/**
 * Tabla de posiciones de los 12 grupos (RF05), actualizada automaticamente
 * por el backend cada vez que se registra un resultado oficial (RF06).
 */
@Named("posicionesBean")
@ViewScoped
public class PosicionesBean implements Serializable {

    @Inject
    private EstadisticasApiClient estadisticasApiClient;

    private List<Grupo> grupos;
    private String grupoSeleccionadoId;
    private List<PosicionTabla> tablaSeleccionada;

    @PostConstruct
    public void inicializar() {
        grupos = estadisticasApiClient.obtenerGrupos();
        if (!grupos.isEmpty()) {
            grupoSeleccionadoId = grupos.get(0).getId();
            cargarTabla();
        }
    }

    public void cargarTabla() {
        tablaSeleccionada = estadisticasApiClient.obtenerPosiciones(grupoSeleccionadoId);
    }

    public List<Grupo> getGrupos() {
        return grupos;
    }

    public String getGrupoSeleccionadoId() {
        return grupoSeleccionadoId;
    }

    public void setGrupoSeleccionadoId(String grupoSeleccionadoId) {
        this.grupoSeleccionadoId = grupoSeleccionadoId;
    }

    public List<PosicionTabla> getTablaSeleccionada() {
        return tablaSeleccionada;
    }
}
