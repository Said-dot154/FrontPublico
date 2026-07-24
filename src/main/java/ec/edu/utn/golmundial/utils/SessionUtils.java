package ec.edu.utn.golmundial.utils;

import jakarta.faces.context.FacesContext;
import java.util.Map;

public class SessionUtils {

    private static Map<String, Object> getSessionMap() {
        return FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
    }

    public static void setUsuarioId(Long id) {
        getSessionMap().put("usuarioId", id);
    }

    public static Long getUsuarioId() {
        Object val = getSessionMap().get("usuarioId");
        if (val instanceof Long) return (Long) val;
        if (val instanceof Number) return ((Number) val).longValue();
        return null;
    }

    public static void setToken(String token) {
        getSessionMap().put("token", token);
    }

    public static String getToken() {
        return (String) getSessionMap().get("token");
    }

    public static void setRol(String rol) {
        getSessionMap().put("rol", rol);
    }

    public static String getRol() {
        return (String) getSessionMap().get("rol");
    }

    public static boolean isLoggedIn() {
        return getToken() != null;
    }

    public static void cerrarSesion() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
    }
}