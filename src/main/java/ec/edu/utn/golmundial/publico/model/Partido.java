package ec.edu.utn.golmundial.publico.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Uno de los 104 partidos del torneo.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Partido implements Serializable {

    private Long id;
    private Seleccion local;
    private Seleccion visitante;
    private Sede sede;
    private LocalDateTime fechaHora;
    private Fase fase;
    private EstadoPartido estado;

    // Marcador (solo tiene sentido si el estado es EN_JUEGO o FINALIZADO)
    private Integer golesLocal;
    private Integer golesVisitante;

    // Cuotas 1X2 vigentes para prediccion (definidas por el backend)
    private Double cuotaLocal;
    private Double cuotaEmpate;
    private Double cuotaVisitante;

    private Long grupoId;
    private String grupoNombre;

    public boolean isAbiertoParaPrediccion() {
        return estado == EstadoPartido.PROGRAMADO
                && fechaHora != null
                && fechaHora.isAfter(LocalDateTime.now());
    }

    public enum Fase {
        FASE_DE_GRUPOS, DIECISEISAVOS, OCTAVOS, CUARTOS, SEMIFINAL, TERCER_PUESTO, FINAL
    }

    public enum EstadoPartido {
        PROGRAMADO, EN_JUEGO, FINALIZADO, SUSPENDIDO
    }
}
