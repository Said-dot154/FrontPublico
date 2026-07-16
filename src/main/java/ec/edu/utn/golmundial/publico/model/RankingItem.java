package ec.edu.utn.golmundial.publico.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Fila del ranking publico de usuarios (RF21): ordenado por saldo y aciertos.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RankingItem implements Serializable {

    private int puesto;
    private String nombreUsuario;
    private double saldo;
    private int prediccionesAcertadas;
    private int prediccionesTotales;
}
