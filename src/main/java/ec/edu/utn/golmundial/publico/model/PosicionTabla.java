package ec.edu.utn.golmundial.publico.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Fila de la tabla de posiciones de un grupo.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PosicionTabla implements Serializable {

    private int puesto;
    private Seleccion seleccion;
    private int puntos;
    private int jugados;
    private int ganados;
    private int empatados;
    private int perdidos;
    private int golesFavor;
    private int golesContra;

    public int getDiferenciaGoles() {
        return golesFavor - golesContra;
    }
}
