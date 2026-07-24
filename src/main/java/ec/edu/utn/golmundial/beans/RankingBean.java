package ec.edu.utn.golmundial.beans;

import ec.edu.utn.golmundial.models.RankingDTO;
import ec.edu.utn.golmundial.services.UtngolcoinApiClient;
import ec.edu.utn.golmundial.services.EstadisticasApiClient;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

@Named
@ViewScoped
public class RankingBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<RankingDTO> rankingGlobal;
    private List<RankingDTO> top3;
    private List<RankingDTO> restoUsuarios;

    private transient UtngolcoinApiClient utngolcoinApiClient;
    private transient EstadisticasApiClient estadisticasApiClient;
    private transient Gson gson;

    @PostConstruct
    public void init() {
        this.utngolcoinApiClient = new UtngolcoinApiClient();
        this.estadisticasApiClient = new EstadisticasApiClient();
        this.gson = new Gson();
        cargarRanking();
    }

    public void cargarRanking() {
        try {
            // Traer Ranking
            String jsonRanking = utngolcoinApiClient.obtenerRanking();
            Type listType = new TypeToken<List<RankingDTO>>(){}.getType();
            List<RankingDTO> rankingAPI = gson.fromJson(jsonRanking, listType);

            // TODO: Aqui idealmente llamariamos a C# para traer a todos los usuarios
            // Como en EstadisticasApiClient no hay un metodo getAllUsers, improvisaremos 
            // con un fallback a un nombre default (Usuario #Id)
            
            if (rankingAPI != null) {
                for (RankingDTO r : rankingAPI) {
                    r.setNombreUsuario("Usuario #" + r.getUsuarioId());
                }
                
                // Ordenar por si acaso
                rankingAPI.sort((a,b) -> Double.compare(b.getTotalApostado(), a.getTotalApostado()));
                
                this.rankingGlobal = rankingAPI;
                this.top3 = new ArrayList<>();
                this.restoUsuarios = new ArrayList<>();
                
                for(int i=0; i<rankingAPI.size(); i++) {
                    if (i < 3) top3.add(rankingAPI.get(i));
                    else restoUsuarios.add(rankingAPI.get(i));
                }
            } else {
                this.rankingGlobal = new ArrayList<>();
                this.top3 = new ArrayList<>();
                this.restoUsuarios = new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<RankingDTO> getTop3() { return top3; }
    public List<RankingDTO> getRestoUsuarios() { return restoUsuarios; }
}

