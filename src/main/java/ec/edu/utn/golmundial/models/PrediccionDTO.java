package ec.edu.utn.golmundial.models;

public class PrediccionDTO {
    private Long id;
    private Long usuarioId;
    private Long partidoId;
    private String pronostico;
    private Double monto;
    private Double cuota;
    
    // Campos extra que devuelve la API Java en /usuario/{id}
    private Double montoApostado;
    private Double cuotaAplicada;
    private String estado;
    private String fechaCreacion;
    
    // Campos computados para la vista
    private String partidoNombre;
    private Double ganancia;

    public PrediccionDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public Long getPartidoId() { return partidoId; }
    public void setPartidoId(Long partidoId) { this.partidoId = partidoId; }
    public String getPronostico() { return pronostico; }
    public void setPronostico(String pronostico) { this.pronostico = pronostico; }
    public Double getMonto() { return monto; }
    public void setMonto(Double monto) { this.monto = monto; }
    public Double getCuota() { return cuota; }
    public void setCuota(Double cuota) { this.cuota = cuota; }
    
    public Double getMontoApostado() { return montoApostado; }
    public void setMontoApostado(Double montoApostado) { this.montoApostado = montoApostado; }
    public Double getCuotaAplicada() { return cuotaAplicada; }
    public void setCuotaAplicada(Double cuotaAplicada) { this.cuotaAplicada = cuotaAplicada; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    
    public String getPartidoNombre() { return partidoNombre; }
    public void setPartidoNombre(String partidoNombre) { this.partidoNombre = partidoNombre; }
    public Double getGanancia() { return ganancia; }
    public void setGanancia(Double ganancia) { this.ganancia = ganancia; }
}

