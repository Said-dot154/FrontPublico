package ec.edu.utn.golmundial.publico.bean;

import ec.edu.utn.golmundial.publico.dto.AuthResponse;
import ec.edu.utn.golmundial.publico.dto.LoginRequest;
import ec.edu.utn.golmundial.publico.dto.RegistroRequest;
import ec.edu.utn.golmundial.publico.model.Usuario;
import ec.edu.utn.golmundial.publico.service.EstadisticasApiClient;
import ec.edu.utn.golmundial.publico.service.UtnGolCoinApiClient;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;

/**
 * Maneja el inicio de sesion y el registro de nuevos usuarios (RF01, RF02, RF03).
 * Al iniciar sesion tambien se consulta si corresponde el bono anti-bancarrota (RF20).
 */
@Named("autenticacionBean")
@ViewScoped
public class AutenticacionBean implements Serializable {

    @Inject
    private EstadisticasApiClient estadisticasApiClient;

    @Inject
    private UtnGolCoinApiClient golCoinApiClient;

    @Inject
    private SesionUsuario sesionUsuario;

    // Formulario de login
    private String usuarioLogin;
    private String contrasenaLogin;

    // Formulario de registro
    private String nombreUsuarioRegistro;
    private String correoRegistro;
    private String contrasenaRegistro;
    private String confirmarContrasenaRegistro;

    public String iniciarSesion() {
        try {
            AuthResponse resp = estadisticasApiClient.login(new LoginRequest(usuarioLogin, contrasenaLogin));
            aplicarSesion(resp);

            boolean recibioBono = golCoinApiClient.reclamarBonoDiarioSiCorresponde(resp.getUsuarioId());
            if (recibioBono) {
                agregarMensaje(FacesMessage.SEVERITY_INFO, "¡Bienvenido de vuelta!",
                        "Recibiste 1 UTNGolCoin de bono diario.");
            }
            return "/index.xhtml?faces-redirect=true";
        } catch (Exception e) {
            agregarMensaje(FacesMessage.SEVERITY_ERROR, "No se pudo iniciar sesion",
                    "Usuario o contrasena incorrectos.");
            return null;
        }
    }

    public String registrarUsuario() {
        if (contrasenaRegistro == null || !contrasenaRegistro.equals(confirmarContrasenaRegistro)) {
            agregarMensaje(FacesMessage.SEVERITY_WARN, "Las contrasenas no coinciden", null);
            return null;
        }
        try {
            AuthResponse resp = estadisticasApiClient.registrar(
                    new RegistroRequest(nombreUsuarioRegistro, correoRegistro, contrasenaRegistro));
            aplicarSesion(resp);
            agregarMensaje(FacesMessage.SEVERITY_INFO, "¡Cuenta creada!",
                    "Recibiste 10 UTNGolCoin de bienvenida.");
            return "/index.xhtml?faces-redirect=true";
        } catch (Exception e) {
            agregarMensaje(FacesMessage.SEVERITY_ERROR, "No se pudo completar el registro",
                    e.getMessage());
            return null;
        }
    }

    public String cerrarSesion() {
        sesionUsuario.cerrarSesion();
        return "/index.xhtml?faces-redirect=true";
    }

    private void aplicarSesion(AuthResponse resp) {
        Usuario usuario = new Usuario(resp.getUsuarioId(), resp.getNombreUsuario(), resp.getCorreo(),
                Usuario.Rol.USUARIO, resp.getTokenJwt());
        sesionUsuario.setUsuario(usuario);
    }

    private void agregarMensaje(FacesMessage.Severity severidad, String resumen, String detalle) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severidad, resumen, detalle));
    }

    // ===== Getters / Setters =====

    public String getUsuarioLogin() {
        return usuarioLogin;
    }

    public void setUsuarioLogin(String usuarioLogin) {
        this.usuarioLogin = usuarioLogin;
    }

    public String getContrasenaLogin() {
        return contrasenaLogin;
    }

    public void setContrasenaLogin(String contrasenaLogin) {
        this.contrasenaLogin = contrasenaLogin;
    }

    public String getNombreUsuarioRegistro() {
        return nombreUsuarioRegistro;
    }

    public void setNombreUsuarioRegistro(String nombreUsuarioRegistro) {
        this.nombreUsuarioRegistro = nombreUsuarioRegistro;
    }

    public String getCorreoRegistro() {
        return correoRegistro;
    }

    public void setCorreoRegistro(String correoRegistro) {
        this.correoRegistro = correoRegistro;
    }

    public String getContrasenaRegistro() {
        return contrasenaRegistro;
    }

    public void setContrasenaRegistro(String contrasenaRegistro) {
        this.contrasenaRegistro = contrasenaRegistro;
    }

    public String getConfirmarContrasenaRegistro() {
        return confirmarContrasenaRegistro;
    }

    public void setConfirmarContrasenaRegistro(String confirmarContrasenaRegistro) {
        this.confirmarContrasenaRegistro = confirmarContrasenaRegistro;
    }
}
