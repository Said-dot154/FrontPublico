package ec.edu.utn.golmundial.beans;

import ec.edu.utn.golmundial.models.BilleteraDTO;
import ec.edu.utn.golmundial.models.PartidoDTO;
import ec.edu.utn.golmundial.models.PrediccionDTO;
import ec.edu.utn.golmundial.services.EstadisticasApiClient;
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
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Named
@ViewScoped
public class PrediccionBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long partidoSeleccionado;
    private String pronostico;
    private Double monto;

    private List<PartidoDTO> partidosProgramados;
    private List<PrediccionDTO> historialOriginal;
    private List<PrediccionDTO> historialPredicciones;

    private String filtroEstado = "";
    private boolean ordenMontoAscendente = false;

    private transient EstadisticasApiClient estadisticasApiClient;
    private transient UtngolcoinApiClient utngolcoinApiClient;
    private transient Gson gson;

    public PrediccionBean() {
        this.estadisticasApiClient = new EstadisticasApiClient();
        this.utngolcoinApiClient = new UtngolcoinApiClient();
        this.gson = new Gson();
    }

    @PostConstruct
    public void init() {
        Long usuarioId = SessionUtils.getUsuarioId();
        if (usuarioId == null) {
            try {
                FacesContext.getCurrentInstance().getExternalContext().redirect("login.xhtml");
                return;
            } catch (Exception e) { e.printStackTrace(); }
        }

        try {
            // Cargar partidos
            String jsonPartidos = estadisticasApiClient.obtenerPartidos();
            Type listType = new TypeToken<List<PartidoDTO>>(){}.getType();
            List<PartidoDTO> todosLosPartidos = gson.fromJson(jsonPartidos, listType);
            this.partidosProgramados = new ArrayList<>();
            LocalDateTime ahora = LocalDateTime.now();
            
            if (todosLosPartidos != null) {
                for (PartidoDTO p : todosLosPartidos) {
                    if ("PROGRAMADO".equalsIgnoreCase(p.getEstado())) {
                        boolean esFuturo = true;
                        String fechaDisplay = "";
                        if (p.getFechaHoraUtc() != null) {
                            try {
                                LocalDateTime fechaPartido = LocalDateTime.parse(p.getFechaHoraUtc().replace("Z", ""));
                                fechaDisplay = " (" + p.getFechaHoraUtc().substring(0, 10) + ")";
                                if (ahora.isAfter(fechaPartido)) esFuturo = false;
                            } catch (Exception ex) {}
                        }
                        
                        if (esFuturo) {
                            p.getEquipoLocal().setNombre(p.getEquipoLocal().getNombre() + fechaDisplay);
                            this.partidosProgramados.add(p);
                        } else {
                            p.getEquipoLocal().setNombre(p.getEquipoLocal().getNombre() + " (Cerrado)");
                            this.partidosProgramados.add(p);
                        }
                    }
                }
            }
            
            // Cargar historial
            try {
                String jsonHistorial = utngolcoinApiClient.obtenerHistorialPredicciones(usuarioId);
                Type typeHistorial = new TypeToken<List<PrediccionDTO>>(){}.getType();
                List<PrediccionDTO> historialAPI = gson.fromJson(jsonHistorial, typeHistorial);
                
                if (historialAPI != null) {
                    for (PrediccionDTO h : historialAPI) {
                        String nombre = "Partido Desconocido";
                        if (todosLosPartidos != null) {
                            for (PartidoDTO p : todosLosPartidos) {
                                if (p.getId().equals(h.getPartidoId())) {
                                    nombre = p.getEquipoLocalNombre().replace("(Cerrado)", "").replaceAll("\\(.*\\)", "") + " vs " + p.getEquipoVisitanteNombre();
                                    break;
                                }
                            }
                        }
                        h.setPartidoNombre(nombre);
                        
                        // Calcular ganancia
                        if ("GANADA".equalsIgnoreCase(h.getEstado())) {
                            double cuota = h.getCuotaAplicada() != null ? h.getCuotaAplicada() : 1.0;
                            h.setGanancia(h.getMontoApostado() * cuota);
                        } else if ("PERDIDA".equalsIgnoreCase(h.getEstado())) {
                            h.setGanancia(-h.getMontoApostado());
                        } else {
                            h.setGanancia(null);
                        }
                    }
                    Collections.reverse(historialAPI);
                    this.historialOriginal = historialAPI;
                    this.historialPredicciones = new ArrayList<>(historialAPI);
                } else {
                    this.historialOriginal = new ArrayList<>();
                    this.historialPredicciones = new ArrayList<>();
                }
            } catch(Exception eh) {
                this.historialOriginal = new ArrayList<>();
                this.historialPredicciones = new ArrayList<>();
            }

        } catch (Exception e) {
            this.partidosProgramados = new ArrayList<>();
            e.printStackTrace();
        }
    }

    public void apostar() {
        try {
            Long usuarioId = SessionUtils.getUsuarioId();
            if (usuarioId == null) return;

            if (partidoSeleccionado != null) {
                for(PartidoDTO p : partidosProgramados) {
                    if(p.getId().equals(partidoSeleccionado)) {
                        if (p.getEquipoLocalNombre().contains("(Cerrado)")) {
                             FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Atención", "El partido ya comenzó o finalizó. No se permiten predicciones."));
                             return;
                        }
                        break;
                    }
                }
            }

            String jsonBilletera = utngolcoinApiClient.obtenerBilletera(usuarioId);
            BilleteraDTO billetera = gson.fromJson(jsonBilletera, BilleteraDTO.class);

            if (billetera == null || billetera.getSaldo() == null) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo recuperar la billetera."));
                return;
            }

            Double saldo = billetera.getSaldo();

            if (monto == null || monto <= 0 || monto > saldo) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No tienes saldo suficiente o el monto es incorrecto."));
                return;
            }

            PrediccionDTO prediccion = new PrediccionDTO();
            prediccion.setUsuarioId(usuarioId);
            prediccion.setPartidoId(partidoSeleccionado);
            prediccion.setPronostico(pronostico);
            prediccion.setMonto(monto);
            prediccion.setCuota(1.5);

            String jsonPrediccion = gson.toJson(prediccion);
            boolean exito = utngolcoinApiClient.enviarPrediccion(jsonPrediccion);

            if (exito) {
                FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Predicción registrada correctamente."));
                FacesContext.getCurrentInstance().getExternalContext().redirect("predicciones.xhtml");
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Fallo al registrar la predicción."));
            }
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if(msg.contains("400") || msg.contains("500")) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error API", "El servidor rechazó la predicción (Verifique si el partido ya comenzó)."));
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", msg));
            }
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Fallo al registrar la predicción."));
        }
    }

    public void filtrar() {
        if (historialOriginal == null) return;
        
        List<PrediccionDTO> filtrados = new ArrayList<>(historialOriginal);
        
        if (filtroEstado != null && !filtroEstado.trim().isEmpty()) {
            filtrados = filtrados.stream()
                .filter(p -> p.getEstado() != null && p.getEstado().equalsIgnoreCase(filtroEstado))
                .collect(Collectors.toList());
        }
        
        if (ordenMontoAscendente) {
            filtrados.sort((p1, p2) -> Double.compare(p1.getMontoApostado(), p2.getMontoApostado()));
        } else {
            filtrados.sort((p1, p2) -> Double.compare(p2.getMontoApostado(), p1.getMontoApostado()));
        }
        
        this.historialPredicciones = filtrados;
    }

    public void alternarOrdenMonto() {
        this.ordenMontoAscendente = !this.ordenMontoAscendente;
        filtrar();
    }

    // Getters y Setters
    public Long getPartidoSeleccionado() { return partidoSeleccionado; }
    public void setPartidoSeleccionado(Long partidoSeleccionado) { this.partidoSeleccionado = partidoSeleccionado; }
    public String getPronostico() { return pronostico; }
    public void setPronostico(String pronostico) { this.pronostico = pronostico; }
    public Double getMonto() { return monto; }
    public void setMonto(Double monto) { this.monto = monto; }
    public List<PartidoDTO> getPartidosProgramados() { return partidosProgramados; }
    public void setPartidosProgramados(List<PartidoDTO> partidosProgramados) { this.partidosProgramados = partidosProgramados; }
    public List<PrediccionDTO> getHistorialPredicciones() { return historialPredicciones; }
    public void setHistorialPredicciones(List<PrediccionDTO> historialPredicciones) { this.historialPredicciones = historialPredicciones; }
    
    public String getFiltroEstado() { return filtroEstado; }
    public void setFiltroEstado(String filtroEstado) { this.filtroEstado = filtroEstado; }
    public boolean isOrdenMontoAscendente() { return ordenMontoAscendente; }
    public void setOrdenMontoAscendente(boolean ordenMontoAscendente) { this.ordenMontoAscendente = ordenMontoAscendente; }
}

