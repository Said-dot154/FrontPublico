package ec.edu.utn.golmundial.publico.bean;

import ec.edu.utn.golmundial.publico.model.Billetera;
import ec.edu.utn.golmundial.publico.model.Transaccion;
import ec.edu.utn.golmundial.publico.service.UtnGolCoinApiClient;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.Comparator;
import java.util.List;

/**
 * Saldo e historial de transacciones de UTNGolCoin del usuario autenticado
 * (RF13, RF14): bono de bienvenida, predicciones, premios y bonos diarios.
 */
@Named("billeteraBean")
@ViewScoped
public class BilleteraBean implements Serializable {

    @Inject
    private UtnGolCoinApiClient golCoinApiClient;

    @Inject
    private SesionUsuario sesionUsuario;

    private Billetera billetera;

    @PostConstruct
    public void inicializar() {
        if (sesionUsuario.isAutenticado()) {
            billetera = golCoinApiClient.obtenerBilletera(sesionUsuario.getUsuario().getId());
        }
    }

    public double getSaldo() {
        return billetera != null ? billetera.getSaldo() : 0;
    }

    public List<Transaccion> getHistorialOrdenado() {
        if (billetera == null || billetera.getHistorial() == null) {
            return List.of();
        }
        return billetera.getHistorial().stream()
                .sorted(Comparator.comparing(Transaccion::getFecha).reversed())
                .toList();
    }

    public boolean isTieneBilletera() {
        return billetera != null;
    }
}
