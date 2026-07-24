package ec.edu.utn.golmundial.beans;

import ec.edu.utn.golmundial.models.EstadisticaDTO;
import ec.edu.utn.golmundial.models.PartidoDTO;
import ec.edu.utn.golmundial.services.EstadisticasApiClient;
import ec.edu.utn.golmundial.utils.SessionUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;

@Named
@ViewScoped
public class EstadisticasBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<EstadisticaDTO> tablaEstadisticas;
    private transient EstadisticasApiClient estadisticasApiClient;
    private transient Gson gson;

    // Métricas dinámicas
    private int partidosTotales = 0;
    private int partidosFinalizados = 0;
    private int partidosProgramados = 0;
    private int totalSelecciones = 0;
    private PartidoDTO partidoDestacado = null;

    public EstadisticasBean() {
        this.estadisticasApiClient = new EstadisticasApiClient();
        this.gson = new Gson();
    }

    @PostConstruct
    public void init() {
        Long usuarioId = SessionUtils.getUsuarioId();
        if (usuarioId == null) {
            try {
                FacesContext.getCurrentInstance().getExternalContext().redirect("login.xhtml");
                return;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        try {
            String jsonPartidos = estadisticasApiClient.obtenerPartidos();
            Type listType = new TypeToken<List<PartidoDTO>>(){}.getType();
            List<PartidoDTO> todosLosPartidos = gson.fromJson(jsonPartidos, listType);

            Map<String, EstadisticaDTO> mapaStats = new HashMap<>();
            
            LocalDateTime ahora = LocalDateTime.now();

            if (todosLosPartidos != null) {
                this.partidosTotales = todosLosPartidos.size();

                for (PartidoDTO p : todosLosPartidos) {
                    // Contar estados
                    if ("FINALIZADO".equalsIgnoreCase(p.getEstado())) {
                        this.partidosFinalizados++;
                    } else if ("PROGRAMADO".equalsIgnoreCase(p.getEstado())) {
                        this.partidosProgramados++;
                        
                        // Determinar partido destacado (el más próximo programado que no haya pasado)
                        boolean esFuturo = true;
                        if (p.getFechaHoraUtc() != null) {
                            try {
                                LocalDateTime fechaPartido = LocalDateTime.parse(p.getFechaHoraUtc().replace("Z", ""));
                                if (ahora.isAfter(fechaPartido)) esFuturo = false;
                            } catch (Exception ex) {}
                        }
                        
                        if (esFuturo && partidoDestacado == null) {
                            partidoDestacado = p;
                        }
                    }
                    
                    String local = p.getEquipoLocalNombre();
                    String visitante = p.getEquipoVisitanteNombre();
                    
                    mapaStats.putIfAbsent(local, new EstadisticaDTO(local));
                    mapaStats.putIfAbsent(visitante, new EstadisticaDTO(visitante));
                    
                    if ("FINALIZADO".equalsIgnoreCase(p.getEstado())) {
                        EstadisticaDTO statLocal = mapaStats.get(local);
                        EstadisticaDTO statVisitante = mapaStats.get(visitante);
                        
                        int golesLoc = p.getGolesLocal() != null ? p.getGolesLocal() : 0;
                        int golesVis = p.getGolesVisitante() != null ? p.getGolesVisitante() : 0;
                        
                        statLocal.setPartidosJugados(statLocal.getPartidosJugados() + 1);
                        statVisitante.setPartidosJugados(statVisitante.getPartidosJugados() + 1);
                        
                        statLocal.setGolesFavor(statLocal.getGolesFavor() + golesLoc);
                        statLocal.setGolesContra(statLocal.getGolesContra() + golesVis);
                        
                        statVisitante.setGolesFavor(statVisitante.getGolesFavor() + golesVis);
                        statVisitante.setGolesContra(statVisitante.getGolesContra() + golesLoc);
                        
                        if (golesLoc > golesVis) {
                            statLocal.setPuntos(statLocal.getPuntos() + 3);
                            statLocal.setVictorias(statLocal.getVictorias() + 1);
                            statVisitante.setDerrotas(statVisitante.getDerrotas() + 1);
                        } else if (golesLoc < golesVis) {
                            statVisitante.setPuntos(statVisitante.getPuntos() + 3);
                            statVisitante.setVictorias(statVisitante.getVictorias() + 1);
                            statLocal.setDerrotas(statLocal.getDerrotas() + 1);
                        } else {
                            statLocal.setPuntos(statLocal.getPuntos() + 1);
                            statLocal.setEmpates(statLocal.getEmpates() + 1);
                            statVisitante.setPuntos(statVisitante.getPuntos() + 1);
                            statVisitante.setEmpates(statVisitante.getEmpates() + 1);
                        }
                    }
                }
            }
            
            this.totalSelecciones = mapaStats.size();

            tablaEstadisticas = new ArrayList<>(mapaStats.values());
            
            for (EstadisticaDTO stat : tablaEstadisticas) {
                stat.setDiferenciaGoles(stat.getGolesFavor() - stat.getGolesContra());
            }

            Collections.sort(tablaEstadisticas, new Comparator<EstadisticaDTO>() {
                @Override
                public int compare(EstadisticaDTO o1, EstadisticaDTO o2) {
                    if (o1.getPuntos() != o2.getPuntos()) {
                        return Integer.compare(o2.getPuntos(), o1.getPuntos());
                    }
                    if (o1.getDiferenciaGoles() != o2.getDiferenciaGoles()) {
                        return Integer.compare(o2.getDiferenciaGoles(), o1.getDiferenciaGoles());
                    }
                    return Integer.compare(o2.getGolesFavor(), o1.getGolesFavor());
                }
            });

        } catch (Exception e) {
            this.tablaEstadisticas = new ArrayList<>();
            e.printStackTrace();
        }
    }

    public List<EstadisticaDTO> getTablaEstadisticas() { return tablaEstadisticas; }
    public void setTablaEstadisticas(List<EstadisticaDTO> tablaEstadisticas) { this.tablaEstadisticas = tablaEstadisticas; }
    
    public int getPartidosTotales() { return partidosTotales; }
    public int getPartidosFinalizados() { return partidosFinalizados; }
    public int getPartidosProgramados() { return partidosProgramados; }
    public int getTotalSelecciones() { return totalSelecciones; }
    public PartidoDTO getPartidoDestacado() { return partidoDestacado; }
}

