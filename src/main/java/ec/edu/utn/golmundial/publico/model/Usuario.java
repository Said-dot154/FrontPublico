package ec.edu.utn.golmundial.publico.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Datos basicos del usuario autenticado en la sesion del frontend publico.
 * La contrasena NUNCA se almacena aqui; solo se usa el token JWT emitido
 * por el Servicio de Estadisticas (que centraliza la autenticacion).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario implements Serializable {

    private Long id;
    private String nombreUsuario;
    private String correo;
    private Rol rol;
    private String tokenJwt;

    public enum Rol {
        ADMINISTRADOR, USUARIO, INVITADO
    }
}
