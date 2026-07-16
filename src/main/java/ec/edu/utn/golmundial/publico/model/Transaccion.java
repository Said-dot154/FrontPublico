package ec.edu.utn.golmundial.publico.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Movimiento del ledger inmutable de UTNGolCoin: bono de bienvenida,
 * predicciones, premios y bonos diarios.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaccion implements Serializable {

    private Long id;
    private Long usuarioId;
    private TipoTransaccion tipo;
    private double monto;          // positivo = ingreso, negativo = egreso
    private double saldoResultante;
    private LocalDateTime fecha;
    private String descripcion;

    public enum TipoTransaccion {
        BONO_BIENVENIDA, PREDICCION_REALIZADA, PREMIO_PAGADO, BONO_DIARIO
    }
}
