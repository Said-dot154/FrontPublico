package ec.edu.utn.golmundial.models;

import com.google.gson.annotations.SerializedName;

public class PartidoDTO {
    private Long id;
    private String faseCodigo;
    private String grupoCodigo;
    private String fechaHoraUtc;
    private String estado;
    private Integer golesLocal;
    private Integer golesVisitante;

    // Objetos anidados que vienen de la API C#
    private EquipoAnidado equipoLocal;
    private EquipoAnidado equipoVisitante;

    // Clase interna para los objetos anidados
    public static class EquipoAnidado {
        private Integer id;
        private String nombre;
        private String codigoFifa;

        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getCodigoFifa() { return codigoFifa; }
        public void setCodigoFifa(String codigoFifa) { this.codigoFifa = codigoFifa; }
    }

    public PartidoDTO() {}

    // Getters que el frontend usa en las tablas XHTML
    public String getEquipoLocalNombre() {
        return equipoLocal != null ? equipoLocal.getNombre() : "TBD";
    }

    public String getEquipoVisitanteNombre() {
        return equipoVisitante != null ? equipoVisitante.getNombre() : "TBD";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFaseCodigo() { return faseCodigo; }
    public void setFaseCodigo(String faseCodigo) { this.faseCodigo = faseCodigo; }
    public String getGrupoCodigo() { return grupoCodigo; }
    public void setGrupoCodigo(String grupoCodigo) { this.grupoCodigo = grupoCodigo; }
    public String getFechaHoraUtc() { return fechaHoraUtc; }
    public void setFechaHoraUtc(String fechaHoraUtc) { this.fechaHoraUtc = fechaHoraUtc; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Integer getGolesLocal() { return golesLocal; }
    public void setGolesLocal(Integer golesLocal) { this.golesLocal = golesLocal; }
    public Integer getGolesVisitante() { return golesVisitante; }
    public void setGolesVisitante(Integer golesVisitante) { this.golesVisitante = golesVisitante; }
    public EquipoAnidado getEquipoLocal() { return equipoLocal; }
    public void setEquipoLocal(EquipoAnidado equipoLocal) { this.equipoLocal = equipoLocal; }
    public EquipoAnidado getEquipoVisitante() { return equipoVisitante; }
    public void setEquipoVisitante(EquipoAnidado equipoVisitante) { this.equipoVisitante = equipoVisitante; }
}