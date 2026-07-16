package ec.edu.utn.golmundial.publico.bean;

import ec.edu.utn.golmundial.publico.dto.PrediccionRequest;
import ec.edu.utn.golmundial.publico.model.Partido;
import ec.edu.utn.golmundial.publico.model.Prediccion;
import ec.edu.utn.golmundial.publico.service.EstadisticasApiClient;
import ec.edu.utn.golmundial.publico.service.UtnGolCoinApiClient;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;

/**
 * Registro de predicciones 1X2 (RF15), con validacion de saldo (RF16),
 * cierre automatico por hora de inicio (RF17), una unica prediccion por
 * partido (RF18) y consulta del estado de las predicciones propias (RF22).
 *
 * Un invitado (sin sesion) puede ver esta pantalla pero no puede predecir (RF26).
 */
@Named("prediccionesBean")
@ViewScoped
public class PrediccionesBean implements Serializable {

    @Inject
    private EstadisticasApiClient estadisticasApiClient;

    @Inject
    private UtnGolCoinApiClient golCoinApiClient;

    @Inject
    private SesionUsuario sesionUsuario;

    private List<Partido> partidosDisponibles;
    private List<Prediccion> misPredicciones;

    private Long partidoSeleccionadoId;
    private Prediccion.ResultadoPronosticado resultadoElegido;
    private double montoApostar;

    @PostConstruct
    public void inicializar() {
        partidosDisponibles = estadisticasApiClient.obtenerCalendario().stream()
                .filter(Partido::isAbiertoParaPrediccion)
                .toList();
        if (sesionUsuario.isAutenticado()) {
            misPredicciones = golCoinApiClient.obtenerPrediccionesUsuario(sesionUsuario.getUsuario().getId());
        }
    }

    public void registrarPrediccion() {
        if (!sesionUsuario.isAutenticado()) {
            agregarMensaje(FacesMessage.SEVERITY_WARN, "Debes iniciar sesion",
                    "Registrate o inicia sesion para poder predecir.");
            return;
        }
        try {
            PrediccionRequest request = new PrediccionRequest(
                    sesionUsuario.getUsuario().getId(), partidoSeleccionadoId, resultadoElegido, montoApostar);
            golCoinApiClient.registrarPrediccion(request);
            agregarMensaje(FacesMessage.SEVERITY_INFO, "¡Prediccion registrada!",
                    "Tu apuesta de " + montoApostar + " UTNGolCoin quedo confirmada.");
            misPredicciones = golCoinApiClient.obtenerPrediccionesUsuario(sesionUsuario.getUsuario().getId());
            montoApostar = 0;
        } catch (IllegalStateException | IllegalArgumentException e) {
            agregarMensaje(FacesMessage.SEVERITY_ERROR, "No se pudo registrar la prediccion", e.getMessage());
        }
    }

    private void agregarMensaje(FacesMessage.Severity severidad, String resumen, String detalle) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severidad, resumen, detalle));
    }

    // ===== Getters / Setters =====

    public List<Partido> getPartidosDisponibles() {
        return partidosDisponibles;
    }

    public List<Prediccion> getMisPredicciones() {
        return misPredicciones;
    }

    public Long getPartidoSeleccionadoId() {
        return partidoSeleccionadoId;
    }

    public void setPartidoSeleccionadoId(Long partidoSeleccionadoId) {
        this.partidoSeleccionadoId = partidoSeleccionadoId;
    }

    public Prediccion.ResultadoPronosticado getResultadoElegido() {
        return resultadoElegido;
    }

    public void setResultadoElegido(Prediccion.ResultadoPronosticado resultadoElegido) {
        this.resultadoElegido = resultadoElegido;
    }

    public double getMontoApostar() {
        return montoApostar;
    }

    public void setMontoApostar(double montoApostar) {
        this.montoApostar = montoApostar;
    }

    public Prediccion.ResultadoPronosticado[] getResultadosPosibles() {
        return Prediccion.ResultadoPronosticado.values();
    }
}
