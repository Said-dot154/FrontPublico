package ec.edu.utn.golmundial.publico.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Estadio/ciudad sede del Mundial 2026 (Estados Unidos, Mexico o Canada).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Sede implements Serializable {

    private Long id;
    private String estadio;
    private String ciudad;
    private String pais;
}
