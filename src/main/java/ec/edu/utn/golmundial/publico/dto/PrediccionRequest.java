package ec.edu.utn.golmundial.publico.dto;

import ec.edu.utn.golmundial.publico.model.Prediccion;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Cuerpo enviado a POST /predicciones en el Servicio UTNGolCoin (RF15).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrediccionRequest {
    private Long usuarioId;
    private Long partidoId;
    private Prediccion.ResultadoPronosticado resultadoPronosticado;
    private double monto;
}
