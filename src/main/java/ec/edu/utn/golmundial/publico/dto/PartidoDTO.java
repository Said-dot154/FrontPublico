package ec.edu.utn.golmundial.publico.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * DTO simplificado de un partido del Mundial 2026.
 * Utilizado por los Managed Beans para alimentar las vistas sin
 * acoplarse al modelo de dominio completo.  En la fase de mocking
 * se inicializa con datos estáticos en {@code @PostConstruct}.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PartidoDTO implements Serializable {

    private Long id;
    private String equipoLocal;
    private String equipoVisitante;
    private LocalDateTime fecha;
    /** Marcador en formato "X - Y", o "VS" si aún no se juega. */
    private String marcador;
    /** PROGRAMADO | EN_JUEGO | FINALIZADO | SUSPENDIDO */
    private String estado;
}
