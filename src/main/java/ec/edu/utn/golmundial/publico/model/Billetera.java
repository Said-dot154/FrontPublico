package ec.edu.utn.golmundial.publico.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * Billetera UTNGolCoin de un usuario: saldo actual e historial de transacciones.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Billetera implements Serializable {

    private Long usuarioId;
    private double saldo;
    private LocalDate ultimoBonoDiario;
    private List<Transaccion> historial;
}
