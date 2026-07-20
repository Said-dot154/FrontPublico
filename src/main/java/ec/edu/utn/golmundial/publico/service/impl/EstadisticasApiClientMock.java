package ec.edu.utn.golmundial.publico.service.impl;

import ec.edu.utn.golmundial.publico.dto.AuthResponse;
import ec.edu.utn.golmundial.publico.dto.LoginRequest;
import ec.edu.utn.golmundial.publico.dto.RegistroRequest;
import ec.edu.utn.golmundial.publico.model.Grupo;
import ec.edu.utn.golmundial.publico.model.Partido;
import ec.edu.utn.golmundial.publico.model.PosicionTabla;
import ec.edu.utn.golmundial.publico.model.Seleccion;
import ec.edu.utn.golmundial.publico.service.EstadisticasApiClient;
import ec.edu.utn.golmundial.publico.util.MockDataGenerator;

import java.util.List;
import java.util.UUID;

/**
 * Implementacion simulada del Servicio de Estadisticas. Se usa mientras
 * api.modoMock=true en web.xml. No realiza llamadas de red: sirve para
 * poder construir y navegar todo el frontend publico de forma autonoma.
 */
public class EstadisticasApiClientMock implements EstadisticasApiClient {

    @Override
    public AuthResponse login(LoginRequest request) {
        // Simulacion: cualquier usuario/contrasena no vacios autentica correctamente.
        if (request.getNombreUsuario() == null || request.getNombreUsuario().isBlank()) {
            throw new IllegalArgumentException("Credenciales invalidas");
        }
        return new AuthResponse(1L, request.getNombreUsuario(),
                request.getNombreUsuario() + "@utn.edu.ec", "USUARIO",
                "mock-jwt-" + UUID.randomUUID());
    }

    @Override
    public AuthResponse registrar(RegistroRequest request) {
        return new AuthResponse(new java.util.Random().nextLong(1000, 9999),
                request.getNombreUsuario(), request.getCorreo(), "USUARIO",
                "mock-jwt-" + UUID.randomUUID());
    }

    @Override
    public List<Partido> obtenerCalendario() {
        return MockDataGenerator.generarCalendario();
    }

    @Override
    public List<Partido> obtenerCalendarioPorGrupo(String grupoId) {
        return MockDataGenerator.generarCalendario().stream()
                .filter(p -> grupoId.equals(p.getGrupoId()))
                .toList();
    }

    @Override
    public Partido obtenerPartido(Long partidoId) {
        String idStr = String.valueOf(partidoId);
        return MockDataGenerator.generarCalendario().stream()
                .filter(p -> idStr.equals(p.getId()))
                .findFirst().orElse(null);
    }

    @Override
    public List<Grupo> obtenerGrupos() {
        return MockDataGenerator.generarGrupos();
    }

    @Override
    public List<PosicionTabla> obtenerPosiciones(String grupoId) {
        return MockDataGenerator.generarPosiciones(grupoId, MockDataGenerator.generarGrupos());
    }

    @Override
    public List<Seleccion> obtenerSelecciones() {
        return MockDataGenerator.generarSelecciones();
    }

    @Override
    public Seleccion obtenerEstadisticasSeleccion(Long seleccionId) {
        return MockDataGenerator.generarSelecciones().stream()
                .filter(s -> s.getId().equals(seleccionId))
                .findFirst().orElse(null);
    }
}
