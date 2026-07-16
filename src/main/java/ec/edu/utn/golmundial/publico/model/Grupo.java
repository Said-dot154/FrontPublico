package ec.edu.utn.golmundial.publico.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Uno de los 12 grupos del torneo, con sus 4 selecciones.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Grupo implements Serializable {

    private Long id;
    private String nombre;                 // "Grupo A", "Grupo B", ...
    private List<Seleccion> selecciones;
}
