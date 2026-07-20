package ec.edu.utn.golmundial.publico.bean;

import ec.edu.utn.golmundial.publico.dto.PosicionDTO;
import ec.edu.utn.golmundial.publico.model.Grupo;
import ec.edu.utn.golmundial.publico.model.PosicionTabla;
import ec.edu.utn.golmundial.publico.service.EstadisticasApiClient;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Tabla de posiciones de los 12 grupos (RF05), actualizada automaticamente
 * por el backend cada vez que se registra un resultado oficial (RF06).
 *
 * <p>Fase de mocking: {@code @PostConstruct} inicializa una lista de
 * {@link PosicionDTO} con 4 equipos simulados, además de la tabla
 * completa vía el servicio mock.</p>
 */
@Named("posicionesBean")
@ViewScoped
public class PosicionesBean implements Serializable {

    @Inject
    private EstadisticasApiClient estadisticasApiClient;

    private List<Grupo> grupos;
    private String grupoSeleccionadoId;
    private List<PosicionTabla> tablaSeleccionada;

    /** Lista simplificada de DTOs con 4 equipos mock */
    private List<PosicionDTO> posicionesDTO;

    @PostConstruct
    public void inicializar() {
        grupos = estadisticasApiClient.obtenerGrupos();
        if (!grupos.isEmpty()) {
            grupoSeleccionadoId = grupos.get(0).getId();
            cargarTabla();
        }

        // Datos mock simplificados (PosicionDTO) — 4 equipos del Grupo A
        posicionesDTO = new ArrayList<>();
        posicionesDTO.add(new PosicionDTO("México", 6, 5));
        posicionesDTO.add(new PosicionDTO("Estados Unidos", 4, 3));
        posicionesDTO.add(new PosicionDTO("Canadá", 3, 2));
        posicionesDTO.add(new PosicionDTO("Panamá", 1, 1));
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

    public List<PosicionDTO> getPosicionesDTO() {
        return posicionesDTO;
    }
}
