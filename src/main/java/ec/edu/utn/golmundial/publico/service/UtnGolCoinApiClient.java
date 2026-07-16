package ec.edu.utn.golmundial.publico.service;

import ec.edu.utn.golmundial.publico.dto.PrediccionRequest;
import ec.edu.utn.golmundial.publico.model.Billetera;
import ec.edu.utn.golmundial.publico.model.Prediccion;
import ec.edu.utn.golmundial.publico.model.RankingItem;

import java.util.List;

/**
 * Contrato hacia el Servicio UTNGolCoin (API REST): billetera, predicciones,
 * liquidacion de premios, bono diario y ranking publico.
 */
public interface UtnGolCoinApiClient {

    Billetera obtenerBilletera(Long usuarioId);

    Prediccion registrarPrediccion(PrediccionRequest request);

    List<Prediccion> obtenerPrediccionesUsuario(Long usuarioId);

    /**
     * Otorga el bono anti-bancarrota si corresponde (RF20). Se invoca al iniciar sesion.
     * @return true si se acredito el bono en este llamado.
     */
    boolean reclamarBonoDiarioSiCorresponde(Long usuarioId);

    List<RankingItem> obtenerRanking();
}
