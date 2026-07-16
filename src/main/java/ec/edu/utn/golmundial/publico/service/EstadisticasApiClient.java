package ec.edu.utn.golmundial.publico.service;

import ec.edu.utn.golmundial.publico.dto.AuthResponse;
import ec.edu.utn.golmundial.publico.dto.LoginRequest;
import ec.edu.utn.golmundial.publico.dto.RegistroRequest;
import ec.edu.utn.golmundial.publico.model.Grupo;
import ec.edu.utn.golmundial.publico.model.Partido;
import ec.edu.utn.golmundial.publico.model.PosicionTabla;
import ec.edu.utn.golmundial.publico.model.Seleccion;

import java.util.List;

/**
 * Contrato hacia el Servicio de Estadisticas (API REST Jakarta EE).
 * Cubre autenticacion (centralizada aqui, RF01/RF02), calendario, grupos,
 * posiciones y estadisticas por seleccion.
 *
 * Existen dos implementaciones (ver paquete service.impl):
 *  - EstadisticasApiClientRest: invoca la API real via Jakarta REST Client.
 *  - EstadisticasApiClientMock: devuelve datos simulados para desarrollar
 *    el frontend antes de que el backend este disponible.
 * La seleccion de una u otra la hace ApiClientProducer segun ApiConfig.isModoMock().
 */
public interface EstadisticasApiClient {

    AuthResponse login(LoginRequest request);

    AuthResponse registrar(RegistroRequest request);

    List<Partido> obtenerCalendario();

    List<Partido> obtenerCalendarioPorGrupo(String grupoId);

    Partido obtenerPartido(Long partidoId);

    List<Grupo> obtenerGrupos();

    List<PosicionTabla> obtenerPosiciones(String grupoId);

    List<Seleccion> obtenerSelecciones();

    Seleccion obtenerEstadisticasSeleccion(Long seleccionId);
}
