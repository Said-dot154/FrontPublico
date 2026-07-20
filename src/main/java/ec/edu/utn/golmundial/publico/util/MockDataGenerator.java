package ec.edu.utn.golmundial.publico.util;

import ec.edu.utn.golmundial.publico.model.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Genera datos simulados con la MISMA forma que devolvera la API real
 * (48 selecciones / 12 grupos / 104 partidos, segun el seed del documento).
 *
 * Esta clase es exclusivamente para poder construir y probar el frontend
 * publico ANTES de que el Servicio de Estadisticas / UTNGolCoin existan.
 * Cuando la API este lista, basta con apagar "api.modoMock" en web.xml
 * y esta clase deja de usarse (ver ApiClientProducer).
 */
public final class MockDataGenerator {

    private static final String[] NOMBRES_GRUPOS = {
            "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L"
    };

    // 48 selecciones de ejemplo (codigo FIFA de 3 letras), agrupadas de a 4 por grupo.
    private static final String[][] SELECCIONES_POR_GRUPO = {
            {"MEX", "USA", "CAN", "PAN"}, {"ARG", "URU", "CHI", "ECU"},
            {"BRA", "COL", "PAR", "BOL"}, {"FRA", "ESP", "POR", "ITA"},
            {"ALE", "ING", "HOL", "BEL"}, {"CRO", "SRB", "SUI", "AUT"},
            {"JPN", "KOR", "AUS", "IRN"}, {"KSA", "QAT", "IRQ", "UAE"},
            {"MAR", "SEN", "NGA", "EGY"}, {"GHA", "CMR", "TUN", "RSA"},
            {"CRC", "JAM", "HON", "CUW"}, {"POL", "UCR", "TUR", "GRE"}
    };

    private static final Sede[] SEDES = {
            new Sede(1L, "Estadio Azteca", "Ciudad de Mexico", "Mexico"),
            new Sede(2L, "MetLife Stadium", "Nueva Jersey", "Estados Unidos"),
            new Sede(3L, "SoFi Stadium", "Los Angeles", "Estados Unidos"),
            new Sede(4L, "AT&T Stadium", "Dallas", "Estados Unidos"),
            new Sede(5L, "BC Place", "Vancouver", "Canada"),
            new Sede(6L, "BMO Field", "Toronto", "Canada"),
    };

    private MockDataGenerator() {
    }

    public static List<Grupo> generarGrupos() {
        List<Grupo> grupos = new ArrayList<>();
        long idSeleccion = 1L;
        for (int g = 0; g < NOMBRES_GRUPOS.length; g++) {
            List<Seleccion> selecciones = new ArrayList<>();
            for (String codigo : SELECCIONES_POR_GRUPO[g]) {
                selecciones.add(crearSeleccion(idSeleccion++, codigo, "Grupo " + NOMBRES_GRUPOS[g]));
            }
            grupos.add(new Grupo(NOMBRES_GRUPOS[g], "Grupo " + NOMBRES_GRUPOS[g], selecciones));
        }
        return grupos;
    }

    public static List<Seleccion> generarSelecciones() {
        List<Seleccion> todas = new ArrayList<>();
        generarGrupos().forEach(gr -> todas.addAll(gr.getSelecciones()));
        return todas;
    }

    private static Seleccion crearSeleccion(long id, String codigo, String grupoNombre) {
        Random r = new Random(id * 31L);
        int jugados = 2;
        int ganados = r.nextInt(3);
        int empatados = r.nextInt(3 - ganados + 1);
        int perdidos = jugados - ganados - empatados;
        int golesFavor = ganados * 2 + r.nextInt(3);
        int golesContra = perdidos + r.nextInt(3);
        return new Seleccion(id, nombreCompleto(codigo), codigo, confederacionDe(codigo),
                "/resources/images/escudos/" + codigo.toLowerCase(Locale.ROOT) + ".png",
                grupoNombre, jugados, ganados, empatados, perdidos, golesFavor, golesContra);
    }

    public static List<Partido> generarCalendario() {
        List<Partido> partidos = new ArrayList<>();
        List<Grupo> grupos = generarGrupos();
        long idPartido = 1L;
        LocalDateTime inicio = LocalDateTime.of(2026, 6, 11, 12, 0);

        // Fase de grupos: cada grupo juega 6 partidos (todos contra todos) = 12*6 = 72
        for (Grupo grupo : grupos) {
            List<Seleccion> s = grupo.getSelecciones();
            int[][] enfrentamientos = {{0, 1}, {2, 3}, {0, 2}, {1, 3}, {0, 3}, {1, 2}};
            for (int[] par : enfrentamientos) {
                Sede sede = SEDES[(int) (idPartido % SEDES.length)];
                LocalDateTime fecha = inicio.plusHours(idPartido * 3L);
                Partido.EstadoPartido estado = idPartido <= 6
                        ? Partido.EstadoPartido.FINALIZADO
                        : Partido.EstadoPartido.PROGRAMADO;

                Partido p = new Partido();
                p.setId(String.valueOf(idPartido));
                p.setLocal(s.get(par[0]));
                p.setVisitante(s.get(par[1]));
                p.setSede(sede);
                p.setFechaHora(fecha);
                p.setFaseCodigoStr(Partido.Fase.FASE_DE_GRUPOS.name());
                p.setEstado(estado);
                p.setGrupoId(grupo.getId());
                p.setGrupoObj(grupo);
                p.setCuotaLocal(1.8 + (idPartido % 5) * 0.1);
                p.setCuotaEmpate(3.1);
                p.setCuotaVisitante(2.4 + (idPartido % 4) * 0.15);
                if (estado == Partido.EstadoPartido.FINALIZADO) {
                    p.setGolesLocal((int) (idPartido % 4));
                    p.setGolesVisitante((int) (idPartido % 3));
                }
                partidos.add(p);
                idPartido++;
            }
        }

        // Fases eliminatorias representativas (dieciseisavos a la final = 32 partidos, simplificado a 12 de ejemplo)
        Partido.Fase[] faseEliminatoria = {
                Partido.Fase.DIECISEISAVOS, Partido.Fase.OCTAVOS, Partido.Fase.CUARTOS,
                Partido.Fase.SEMIFINAL, Partido.Fase.TERCER_PUESTO, Partido.Fase.FINAL
        };
        List<Seleccion> todas = generarSelecciones();
        for (Partido.Fase fase : faseEliminatoria) {
            Sede sede = SEDES[(int) (idPartido % SEDES.length)];
            LocalDateTime fecha = inicio.plusDays(20).plusHours(idPartido);
            Partido p = new Partido();
            p.setId(String.valueOf(idPartido));
            p.setLocal(todas.get((int) (idPartido % todas.size())));
            p.setVisitante(todas.get((int) ((idPartido + 5) % todas.size())));
            p.setSede(sede);
            p.setFechaHora(fecha);
            p.setFaseCodigoStr(fase.name());
            p.setEstado(Partido.EstadoPartido.PROGRAMADO);
            p.setCuotaLocal(2.0);
            p.setCuotaEmpate(3.0);
            p.setCuotaVisitante(2.2);
            partidos.add(p);
            idPartido++;
        }

        return partidos;
    }

    public static List<PosicionTabla> generarPosiciones(String grupoId, List<Grupo> grupos) {
        Grupo grupo = grupos.stream().filter(g -> g.getId().equals(grupoId)).findFirst()
                .orElse(grupos.get(0));
        List<PosicionTabla> tabla = new ArrayList<>();
        List<Seleccion> selecciones = new ArrayList<>(grupo.getSelecciones());
        selecciones.sort((a, b) -> {
            int puntosA = a.getGanados() * 3 + a.getEmpatados();
            int puntosB = b.getGanados() * 3 + b.getEmpatados();
            if (puntosB != puntosA) return puntosB - puntosA;
            return b.getDiferenciaGoles() - a.getDiferenciaGoles();
        });
        int puesto = 1;
        for (Seleccion s : selecciones) {
            int puntos = s.getGanados() * 3 + s.getEmpatados();
            tabla.add(new PosicionTabla(puesto++, s, puntos, s.getPartidosJugados(),
                    s.getGanados(), s.getEmpatados(), s.getPerdidos(),
                    s.getGolesFavor(), s.getGolesContra()));
        }
        return tabla;
    }

    public static List<RankingItem> generarRanking() {
        String[] nombres = {"messifan26", "canada_gol", "utn_predictor", "azteca_fan",
                "goleador_pro", "estrella10", "mundialista", "futboluna", "cracklegacy", "penal_cert"};
        List<RankingItem> ranking = new ArrayList<>();
        Random r = new Random(7);
        for (int i = 0; i < nombres.length; i++) {
            double saldo = 10 + r.nextInt(60);
            int totales = 3 + r.nextInt(10);
            int acertadas = (int) (totales * (0.3 + r.nextDouble() * 0.5));
            ranking.add(new RankingItem(i + 1, nombres[i], saldo, acertadas, totales));
        }
        ranking.sort(Comparator.comparingDouble(RankingItem::getSaldo).reversed());
        for (int i = 0; i < ranking.size(); i++) {
            ranking.get(i).setPuesto(i + 1);
        }
        return ranking;
    }

    private static String confederacionDe(String codigo) {
        return switch (codigo) {
            case "ARG", "BRA", "URU", "COL", "CHI", "ECU", "PAR", "BOL" -> "CONMEBOL";
            case "MEX", "USA", "CAN", "PAN", "CRC", "JAM", "HON", "CUW" -> "CONCACAF";
            case "MAR", "SEN", "NGA", "EGY", "GHA", "CMR", "TUN", "RSA" -> "CAF";
            case "JPN", "KOR", "AUS", "IRN", "KSA", "QAT", "IRQ", "UAE" -> "AFC";
            default -> "UEFA";
        };
    }

    private static String nombreCompleto(String codigo) {
        Map<String, String> nombres = Map.ofEntries(
                Map.entry("MEX", "Mexico"), Map.entry("USA", "Estados Unidos"), Map.entry("CAN", "Canada"),
                Map.entry("ARG", "Argentina"), Map.entry("BRA", "Brasil"), Map.entry("FRA", "Francia"),
                Map.entry("ESP", "Espana"), Map.entry("ALE", "Alemania"), Map.entry("ING", "Inglaterra"),
                Map.entry("POR", "Portugal"), Map.entry("ITA", "Italia"), Map.entry("HOL", "Holanda"),
                Map.entry("BEL", "Belgica"), Map.entry("URU", "Uruguay"), Map.entry("COL", "Colombia")
        );
        return nombres.getOrDefault(codigo, codigo);
    }
}
