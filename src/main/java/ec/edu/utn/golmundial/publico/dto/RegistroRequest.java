package ec.edu.utn.golmundial.publico.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Cuerpo enviado a POST /auth/registro en el Servicio de Estadisticas.
 * Al crear la cuenta, el backend acredita automaticamente 10 UTNGolCoin (RF01).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistroRequest {
    private String nombreUsuario;
    private String correo;
    private String contrasena;
}
