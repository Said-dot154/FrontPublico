package ec.edu.utn.golmundial.publico.bean;

import ec.edu.utn.golmundial.publico.dto.PosicionDTO;
import ec.edu.utn.golmundial.publico.model.Grupo;
import ec.edu.utn.golmundial.publico.model.PosicionTabla;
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
 * Tabla de posiciones de los 12 grupos (RF05), actualizada automaticamente
 * por el backend cada vez que se registra un resultado oficial (RF06).
 *
 * <p>Consume la API REST via {@link EstadisticasApiClient} (inyectado por CDI).
 * Si la API no esta disponible, aplica <strong>Degradacion Controlada</strong>:
 * muestra un mensaje de advertencia y tablas vacias.</p>
 */
@Named("posicionesBean")
@ViewScoped
public class PosicionesBean implements Serializable {

    private static final Logger LOG = Logger.getLogger(PosicionesBean.class.getName());

    @Inject
    private EstadisticasApiClient estadisticasApiClient;

    private List<Grupo> grupos;
    private String grupoSeleccionadoId;
    private List<PosicionTabla> tablaSeleccionada;

    /** Lista simplificada de DTOs para la vista rápida en index.xhtml */
    private List<PosicionDTO> posicionesDTO;

    @PostConstruct
    public void inicializar() {
        try {
            grupos = estadisticasApiClient.obtenerGrupos();
            if (!grupos.isEmpty()) {
                grupoSeleccionadoId = grupos.get(0).getId();
                cargarTabla();

                // Mapear las posiciones del primer grupo a PosicionDTO para index.xhtml
                posicionesDTO = new ArrayList<>();
                for (PosicionTabla pt : tablaSeleccionada) {
                    posicionesDTO.add(convertirAPosicionDTO(pt));
                }
            } else {
                tablaSeleccionada = Collections.emptyList();
                posicionesDTO = Collections.emptyList();
            }

        } catch (ApiNoDisponibleException e) {
            LOG.log(Level.WARNING, "API de estadisticas no disponible al cargar posiciones", e);
            grupos = Collections.emptyList();
            tablaSeleccionada = Collections.emptyList();
            posicionesDTO = Collections.emptyList();
            agregarMensajeError("El servicio de posiciones no esta disponible temporalmente. "
                    + "Se mostraran los datos cuando el servicio vuelva a estar en linea.");
        }
    }

    /**
     * Convierte un modelo {@link PosicionTabla} a un {@link PosicionDTO} simplificado.
     */
    private PosicionDTO convertirAPosicionDTO(PosicionTabla pt) {
        String equipo = pt.getSeleccion() != null ? pt.getSeleccion().getNombre() : "Desconocido";
        int puntos = pt.getPuntos();
        int gf = pt.getGolesFavor();
        return new PosicionDTO(equipo, puntos, gf);
    }

    public void cargarTabla() {
        try {
            tablaSeleccionada = estadisticasApiClient.obtenerPosiciones(grupoSeleccionadoId);
        } catch (ApiNoDisponibleException e) {
            LOG.log(Level.WARNING, "API no disponible al cargar tabla del grupo " + grupoSeleccionadoId, e);
            tablaSeleccionada = Collections.emptyList();
            agregarMensajeError("No se pudieron cargar las posiciones del grupo seleccionado.");
        }
    }

    private void agregarMensajeError(String detalle) {
        FacesContext fc = FacesContext.getCurrentInstance();
        if (fc != null) {
            fc.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_WARN, "⚠ Servicio no disponible", detalle));
        }
    }

    // ===== Getters / Setters =====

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

    public List<PosicionDTO> getPosicionesDTO() {
        return posicionesDTO;
    }
}
