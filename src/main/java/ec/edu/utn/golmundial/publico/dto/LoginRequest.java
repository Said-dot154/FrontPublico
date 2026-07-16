package ec.edu.utn.golmundial.publico.dto;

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
    private String nombreUsuario;
    private String contrasena;
}
