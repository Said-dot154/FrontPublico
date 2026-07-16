package ec.edu.utn.golmundial.publico.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Prediccion 1X2 realizada por un usuario sobre un partido.
 * Gestionada por el Servicio UTNGolCoin.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Prediccion implements Serializable {

    private Long id;
    private Long usuarioId;
    private Partido partido;
    private ResultadoPronosticado resultadoPronosticado;
    private double monto;
    private double cuotaAplicada;
    private EstadoPrediccion estado;
    private LocalDateTime fechaRegistro;
    private Double montoGanado; // null hasta liquidar

    public enum ResultadoPronosticado {
        GANA_LOCAL, EMPATE, GANA_VISITANTE
    }

    public enum EstadoPrediccion {
        PENDIENTE, GANADA, PERDIDA
    }
}
