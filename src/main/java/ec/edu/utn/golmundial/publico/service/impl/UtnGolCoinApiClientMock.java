package ec.edu.utn.golmundial.publico.service.impl;

import ec.edu.utn.golmundial.publico.dto.PrediccionRequest;
import ec.edu.utn.golmundial.publico.model.Billetera;
import ec.edu.utn.golmundial.publico.model.Partido;
import ec.edu.utn.golmundial.publico.model.Prediccion;
import ec.edu.utn.golmundial.publico.model.RankingItem;
import ec.edu.utn.golmundial.publico.model.Transaccion;
import ec.edu.utn.golmundial.publico.service.UtnGolCoinApiClient;
import ec.edu.utn.golmundial.publico.util.MockDataGenerator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Implementacion simulada del Servicio UTNGolCoin. Mantiene el estado
 * (saldo, transacciones, predicciones) en memoria durante la vida de la
 * aplicacion, solo para efectos de desarrollo y demostracion del frontend.
 */
public class UtnGolCoinApiClientMock implements UtnGolCoinApiClient {

    // Estado simulado en memoria, por usuarioId
    private static final ConcurrentHashMap<Long, Billetera> BILLETERAS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Long, List<Prediccion>> PREDICCIONES = new ConcurrentHashMap<>();
    private static final AtomicLong SECUENCIA_PREDICCION = new AtomicLong(1);

    @Override
    public Billetera obtenerBilletera(Long usuarioId) {
        return BILLETERAS.computeIfAbsent(usuarioId, this::crearBilleteraConBonoBienvenida);
    }

    @Override
    public Prediccion registrarPrediccion(PrediccionRequest request) {
        Billetera billetera = obtenerBilletera(request.getUsuarioId());

        if (request.getMonto() <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero");
        }
        if (request.getMonto() > billetera.getSaldo()) {
            throw new IllegalStateException("Saldo insuficiente para registrar la prediccion");
        }
        boolean yaPredijo = PREDICCIONES.getOrDefault(request.getUsuarioId(), List.of()).stream()
                .anyMatch(p -> p.getPartido().getId().equals(request.getPartidoId()));
        if (yaPredijo) {
            throw new IllegalStateException("Ya existe una prediccion registrada para este partido");
        }

        Partido partidoMock = MockDataGenerator.generarCalendario().stream()
                .filter(p -> p.getId().equals(request.getPartidoId())).findFirst().orElseThrow();

        if (!partidoMock.isAbiertoParaPrediccion()) {
            throw new IllegalStateException("El partido ya inicio: la prediccion esta cerrada");
        }

        double cuota = switch (request.getResultadoPronosticado()) {
            case GANA_LOCAL -> partidoMock.getCuotaLocal();
            case EMPATE -> partidoMock.getCuotaEmpate();
            case GANA_VISITANTE -> partidoMock.getCuotaVisitante();
        };

        Prediccion prediccion = new Prediccion(
                SECUENCIA_PREDICCION.getAndIncrement(), request.getUsuarioId(), partidoMock,
                request.getResultadoPronosticado(), request.getMonto(), cuota,
                Prediccion.EstadoPrediccion.PENDIENTE, LocalDateTime.now(), null);

        PREDICCIONES.computeIfAbsent(request.getUsuarioId(), k -> new ArrayList<>()).add(prediccion);

        double nuevoSaldo = billetera.getSaldo() - request.getMonto();
        billetera.setSaldo(nuevoSaldo);
        billetera.getHistorial().add(new Transaccion(null, request.getUsuarioId(),
                Transaccion.TipoTransaccion.PREDICCION_REALIZADA, -request.getMonto(), nuevoSaldo,
                LocalDateTime.now(), "Prediccion sobre partido #" + request.getPartidoId()));

        return prediccion;
    }

    @Override
    public List<Prediccion> obtenerPrediccionesUsuario(Long usuarioId) {
        return PREDICCIONES.getOrDefault(usuarioId, List.of());
    }

    @Override
    public boolean reclamarBonoDiarioSiCorresponde(Long usuarioId) {
        Billetera billetera = obtenerBilletera(usuarioId);
        boolean corresponde = billetera.getSaldo() <= 0
                && !LocalDateTime.now().toLocalDate().equals(billetera.getUltimoBonoDiario());
        if (corresponde) {
            double nuevoSaldo = billetera.getSaldo() + 1;
            billetera.setSaldo(nuevoSaldo);
            billetera.setUltimoBonoDiario(LocalDateTime.now().toLocalDate());
            billetera.getHistorial().add(new Transaccion(null, usuarioId,
                    Transaccion.TipoTransaccion.BONO_DIARIO, 1, nuevoSaldo,
                    LocalDateTime.now(), "Bono diario anti-bancarrota"));
        }
        return corresponde;
    }

    @Override
    public List<RankingItem> obtenerRanking() {
        return MockDataGenerator.generarRanking();
    }

    private Billetera crearBilleteraConBonoBienvenida(Long usuarioId) {
        Billetera billetera = new Billetera(usuarioId, 10.0, null, new ArrayList<>());
        billetera.getHistorial().add(new Transaccion(null, usuarioId,
                Transaccion.TipoTransaccion.BONO_BIENVENIDA, 10, 10,
                LocalDateTime.now(), "Bono de bienvenida"));
        return billetera;
    }
}
