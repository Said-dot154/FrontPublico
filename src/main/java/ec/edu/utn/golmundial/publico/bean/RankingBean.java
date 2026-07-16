package ec.edu.utn.golmundial.publico.bean;

import ec.edu.utn.golmundial.publico.model.RankingItem;
import ec.edu.utn.golmundial.publico.service.UtnGolCoinApiClient;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;

/**
 * Clasificacion publica de usuarios segun saldo de UTNGolCoin y aciertos
 * acumulados (RF21). Visible tambien para invitados.
 */
@Named("rankingBean")
@ViewScoped
public class RankingBean implements Serializable {

    @Inject
    private UtnGolCoinApiClient golCoinApiClient;

    private List<RankingItem> ranking;

    @PostConstruct
    public void inicializar() {
        ranking = golCoinApiClient.obtenerRanking();
    }

    public List<RankingItem> getRanking() {
        return ranking;
    }
}
