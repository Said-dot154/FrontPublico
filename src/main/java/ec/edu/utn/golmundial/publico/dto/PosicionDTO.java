package ec.edu.utn.golmundial.publico.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * DTO simplificado de una fila de la tabla de posiciones.
 * Contiene los atributos mínimos para mostrar el ranking de un grupo.
 * Se inicializa con datos mock en {@code @PostConstruct}.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PosicionDTO implements Serializable {

    private String equipo;
    private int puntos;
    private int golesFavor;
}
