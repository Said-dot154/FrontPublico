package ec.edu.utn.golmundial.beans;

import ec.edu.utn.golmundial.models.BilleteraDTO;
import ec.edu.utn.golmundial.models.TransaccionDTO;
import ec.edu.utn.golmundial.services.UtngolcoinApiClient;
import ec.edu.utn.golmundial.utils.SessionUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

@Named
@ViewScoped
public class BilleteraBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private Double saldo = 0.0;
    private List<TransaccionDTO> historialTransacciones;

    private transient UtngolcoinApiClient utngolcoinApiClient;
    private transient Gson gson;

    public BilleteraBean() {
        this.utngolcoinApiClient = new UtngolcoinApiClient();
        this.gson = new Gson();
        this.historialTransacciones = new ArrayList<>();
    }

    @PostConstruct
    public void init() {
        cargarBilletera();
    }

    public void cargarBilletera() {
        Long usuarioId = SessionUtils.getUsuarioId();
        if (usuarioId == null) return;

        try {
            // Cargar saldo
            String jsonBilletera = utngolcoinApiClient.obtenerBilletera(usuarioId);
            BilleteraDTO dto = gson.fromJson(jsonBilletera, BilleteraDTO.class);
            if (dto != null && dto.getSaldo() != null) {
                this.saldo = dto.getSaldo();
            }

            // Cargar historial
            String jsonTransacciones = utngolcoinApiClient.obtenerHistorialTransacciones(usuarioId);
            Type listType = new TypeToken<List<TransaccionDTO>>(){}.getType();
            List<TransaccionDTO> transaccionesAPI = gson.fromJson(jsonTransacciones, listType);
            if (transaccionesAPI != null) {
                // Ordenar más recientes primero
                Collections.reverse(transaccionesAPI);
                this.historialTransacciones = transaccionesAPI;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void reclamarBonoBancarrota() {
        Long usuarioId = SessionUtils.getUsuarioId();
        if (usuarioId == null) return;

        try {
            boolean exito = utngolcoinApiClient.reclamarBonoBancarrota(usuarioId);
            if (exito) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "¡Bono reclamado!"));
                cargarBilletera(); 
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No puedes reclamar el bono."));
            }
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage() != null ? e.getMessage() : "Fallo en el servidor."));
        }
    }

    public Double getSaldo() { return saldo; }
    public void setSaldo(Double saldo) { this.saldo = saldo; }

    public List<TransaccionDTO> getHistorialTransacciones() { return historialTransacciones; }
    public void setHistorialTransacciones(List<TransaccionDTO> historialTransacciones) { this.historialTransacciones = historialTransacciones; }
}

