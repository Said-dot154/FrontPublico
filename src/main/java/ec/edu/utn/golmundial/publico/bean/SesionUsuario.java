package ec.edu.utn.golmundial.publico.bean;

import ec.edu.utn.golmundial.publico.model.Usuario;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;

import java.io.Serializable;

/**
 * Guarda al usuario autenticado durante la sesion HTTP (RF25: diferencia
 * administrador, usuario registrado e invitado). Un usuario sin sesion
 * se considera INVITADO (RF26): puede navegar calendario, estadisticas y
 * posiciones, pero no predecir ni ver billetera.
 */
@Named("sesionUsuario")
@SessionScoped
public class SesionUsuario implements Serializable {

    private Usuario usuario;

    public boolean isAutenticado() {
        return usuario != null;
    }

    public boolean isInvitado() {
        return usuario == null;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getNombreParaMostrar() {
        return isAutenticado() ? usuario.getNombreUsuario() : "Invitado";
    }

    public void cerrarSesion() {
        this.usuario = null;
    }
}
