package ec.edu.utn.golmundial.publico.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Representa a una seleccion participante del Mundial 2026.
 * Se recibe desde el Servicio de Estadisticas (API REST).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Seleccion implements Serializable {

    private Long id;
    private String nombre;
    private String codigoFifa;      // ej: ARG, BRA, MEX
    private String confederacion;   // Conmebol, Uefa, Concacaf, etc.
    private String escudoUrl;
    private String grupoNombre;     // ej: "Grupo A"

    // Estadisticas agregadas del torneo (calculadas por el backend)
    private int partidosJugados;
    private int ganados;
    private int empatados;
    private int perdidos;
    private int golesFavor;
    private int golesContra;

    public int getDiferenciaGoles() {
        return golesFavor - golesContra;
    }
}
