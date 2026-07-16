package ec.edu.utn.golmundial.publico.bean;

import ec.edu.utn.golmundial.publico.model.Seleccion;
import ec.edu.utn.golmundial.publico.service.EstadisticasApiClient;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;

/**
 * Estadisticas por seleccion: partidos jugados, ganados, empatados, perdidos
 * y goles a favor/en contra (RF07).
 */
@Named("estadisticasBean")
@ViewScoped
public class EstadisticasBean implements Serializable {

    @Inject
    private EstadisticasApiClient estadisticasApiClient;

    private List<Seleccion> selecciones;
    private String filtroTexto;

    @PostConstruct
    public void inicializar() {
        selecciones = estadisticasApiClient.obtenerSelecciones();
    }

    public List<Seleccion> getSeleccionesFiltradas() {
        if (filtroTexto == null || filtroTexto.isBlank()) {
            return selecciones;
        }
        String texto = filtroTexto.toLowerCase();
        return selecciones.stream()
                .filter(s -> s.getNombre().toLowerCase().contains(texto)
                        || s.getCodigoFifa().toLowerCase().contains(texto))
                .toList();
    }

    public List<Seleccion> getSelecciones() {
        return selecciones;
    }

    public String getFiltroTexto() {
        return filtroTexto;
    }

    public void setFiltroTexto(String filtroTexto) {
        this.filtroTexto = filtroTexto;
    }
}
