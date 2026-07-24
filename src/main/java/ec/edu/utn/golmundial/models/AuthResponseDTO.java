package ec.edu.utn.golmundial.models;

public class AuthResponseDTO {
    private String token;
    private Long usuarioId;
    private String rol;

    public AuthResponseDTO() {}

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}