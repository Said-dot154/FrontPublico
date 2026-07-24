package ec.edu.utn.golmundial.models;
public class RankingDTO {
    private Long usuarioId;
    private Double totalApostado;
    private String nombreUsuario; // Campo llenado combinando con C#
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public Double getTotalApostado() { return totalApostado; }
    public void setTotalApostado(Double totalApostado) { this.totalApostado = totalApostado; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
}
