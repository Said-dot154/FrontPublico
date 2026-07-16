package ec.edu.utn.golmundial.publico.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Respuesta de login/registro: token JWT y datos basicos del usuario.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private Long usuarioId;
    private String nombreUsuario;
    private String correo;
    private String rol;
    private String tokenJwt;
}
