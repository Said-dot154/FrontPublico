package ec.edu.utn.golmundial.publico.model;

import jakarta.json.bind.annotation.JsonbProperty;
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

    @JsonbProperty("codigo")
    private String id;
    
    @JsonbProperty("nombre")
    private String nombre;                 // "Grupo A", "Grupo B", ...
    private List<Seleccion> selecciones;
}
