package ec.edu.utn.golmundial.beans;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import ec.edu.utn.golmundial.models.PartidoDTO;
import ec.edu.utn.golmundial.services.EstadisticasApiClient;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.List;

@Named
@ViewScoped
public class CalendarioBean implements Serializable {
    private List<PartidoDTO> partidos;
    private EstadisticasApiClient estadisticasApiClient;
    private Gson gson;

    public CalendarioBean() {
        this.estadisticasApiClient = new EstadisticasApiClient();
        this.gson = new Gson();
    }

    @PostConstruct
    public void init() {
        try {
            String jsonPartidos = estadisticasApiClient.obtenerPartidos();
            Type listType = new TypeToken<List<PartidoDTO>>(){}.getType();
            this.partidos = gson.fromJson(jsonPartidos, listType);
        } catch (Exception e) {
            this.partidos = new java.util.ArrayList<>();
            e.printStackTrace();
        }
    }

    public List<PartidoDTO> getPartidos() {
        return partidos;
    }

    public void setPartidos(List<PartidoDTO> partidos) {
        this.partidos = partidos;
    }
}
