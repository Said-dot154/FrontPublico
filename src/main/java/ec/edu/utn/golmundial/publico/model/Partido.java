package ec.edu.utn.golmundial.publico.model;

import jakarta.json.bind.annotation.JsonbProperty;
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

    private String id;
    
    @JsonbProperty("equipoLocal")
    private Seleccion local;
    
    @JsonbProperty("equipoVisitante")
    private Seleccion visitante;
    
    private Sede sede;
    
    @JsonbProperty("fechaHoraUtc")
    private LocalDateTime fechaHora;
    
    // El backend .NET devuelve un objeto Fase, no un Enum directamente.
    // Usaremos JsonObject o cambiaremos el tipo.
    // Por simplicidad para no romper la UI, mapearemos faseCodigo
    @JsonbProperty("faseCodigo")
    private String faseCodigoStr;
    
    public Fase getFase() {
        if (faseCodigoStr == null) return null;
        try {
            return Fase.valueOf(faseCodigoStr);
        } catch (Exception e) {
            return Fase.FASE_DE_GRUPOS;
        }
    }
    
    private EstadoPartido estado;

    // Marcador (solo tiene sentido si el estado es EN_JUEGO o FINALIZADO)
    private Integer golesLocal;
    private Integer golesVisitante;

    // Cuotas 1X2 vigentes para prediccion (definidas por el backend)
    private Double cuotaLocal;
    private Double cuotaEmpate;
    private Double cuotaVisitante;

    @JsonbProperty("grupoCodigo")
    private String grupoId;
    
    @JsonbProperty("grupo")
    private Grupo grupoObj;

    public String getGrupoNombre() {
        return grupoObj != null ? grupoObj.getNombre() : (grupoId != null ? "Grupo " + grupoId : "");
    }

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
