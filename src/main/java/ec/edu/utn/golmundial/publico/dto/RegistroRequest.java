package ec.edu.utn.golmundial.publico.dto;

import jakarta.json.bind.annotation.JsonbProperty;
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
    @JsonbProperty("Username")
    private String nombreUsuario;
    
    @JsonbProperty("Nombre")
    private String correo;
    
    @JsonbProperty("Password")
    private String contrasena;
}
