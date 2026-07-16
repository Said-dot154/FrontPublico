package ec.edu.utn.golmundial.publico.dto;

import jakarta.json.bind.annotation.JsonbProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Cuerpo enviado a POST /auth/login en el Servicio de Estadisticas.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    @JsonbProperty("Username")
    private String nombreUsuario;
    
    @JsonbProperty("Password")
    private String contrasena;
}
