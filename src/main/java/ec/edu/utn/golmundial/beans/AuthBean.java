package ec.edu.utn.golmundial.beans;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ec.edu.utn.golmundial.models.AuthRequestDTO;
import ec.edu.utn.golmundial.services.AuthApiClient;
import ec.edu.utn.golmundial.utils.SessionUtils;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.Base64;
import java.util.Map;

@Named
@ViewScoped
public class AuthBean implements Serializable {
    private String username;
    private String password;
    private String nombre;

    private AuthApiClient authApiClient;
    private Gson gson;

    public AuthBean() {
        this.authApiClient = new AuthApiClient();
        this.gson = new Gson();
    }

    public String iniciarSesion() {
        try {
            AuthRequestDTO request = new AuthRequestDTO();
            request.setUsername(this.username);
            request.setPassword(this.password);

            String jsonRequest = gson.toJson(request);
            String jsonResponse = authApiClient.login(jsonRequest);

            JsonObject responseObj = JsonParser.parseString(jsonResponse).getAsJsonObject();
            String token = responseObj.has("token") ? responseObj.get("token").getAsString() : null;

            if (token != null && !token.isEmpty()) {
                SessionUtils.setToken(token);

                // Decodificar JWT para extraer userId y rol y el username
                String[] parts = token.split("\\.");
                if (parts.length >= 2) {
                    String payload = new String(Base64.getUrlDecoder().decode(parts[1]));
                    JsonObject claims = JsonParser.parseString(payload).getAsJsonObject();
                    if (claims.has("userId")) {
                        SessionUtils.setUsuarioId(claims.get("userId").getAsLong());
                    }
                    if (claims.has("http://schemas.microsoft.com/ws/2008/06/identity/claims/role")) {
                        SessionUtils.setRol(claims.get("http://schemas.microsoft.com/ws/2008/06/identity/claims/role").getAsString());
                    }
                    if (claims.has("sub")) {
                        FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("nombreUsuario", claims.get("sub").getAsString());
                    }
                }

                return "index?faces-redirect=true";
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se recibió token del servidor."));
                return null;
            }
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if (msg != null && msg.contains("401")) {
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Credenciales incorrectas", "Usuario o contraseña no válidos."));
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error de conexión", "No se pudo conectar con el servidor."));
            }
            return null;
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error de red", "No se pudo conectar con la API."));
            return null;
        }
    }

    public String registrarse() {
        try {
            AuthRequestDTO request = new AuthRequestDTO();
            request.setUsername(this.username);
            request.setPassword(this.password);
            request.setNombre(this.nombre);

            String jsonRequest = gson.toJson(request);
            String jsonResponse = authApiClient.register(jsonRequest);

            JsonObject responseObj = JsonParser.parseString(jsonResponse).getAsJsonObject();
            String token = responseObj.has("token") ? responseObj.get("token").getAsString() : null;

            if (token != null && !token.isEmpty()) {
                FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Registro exitoso", "Tu cuenta fue creada. Ahora inicia sesión."));
                return "login?faces-redirect=true";
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo completar el registro."));
                return null;
            }
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if (msg != null && msg.contains("400")) {
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Usuario existente", "Ese nombre de usuario ya está registrado."));
            } else {
                FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error de conexión", "No se pudo conectar con el servidor."));
            }
            return null;
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error de red", "No se pudo conectar con la API."));
            return null;
        }
    }

    public boolean isLoggedIn() {
        return SessionUtils.isLoggedIn();
    }

    public String getNombreUsuario() {
        return (String) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("nombreUsuario");
    }

    public String cerrarSesion() {
        SessionUtils.cerrarSesion();
        return "login?faces-redirect=true";
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}