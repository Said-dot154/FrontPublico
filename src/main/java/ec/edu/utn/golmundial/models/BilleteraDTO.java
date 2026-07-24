package ec.edu.utn.golmundial.models;

public class BilleteraDTO {
    private Long id;
    private Long usuarioId;
    private Double saldo;

    public BilleteraDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    
    public Double getSaldo() { return saldo; }
    public void setSaldo(Double saldo) { this.saldo = saldo; }
}
