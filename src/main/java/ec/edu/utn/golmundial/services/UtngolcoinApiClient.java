package ec.edu.utn.golmundial.services;

import ec.edu.utn.golmundial.config.ApiConfig;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class UtngolcoinApiClient {

    private final HttpClient httpClient;

    public UtngolcoinApiClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public String obtenerBilletera(Long usuarioId) {
        if (ApiConfig.MOCK_MODE) {
            return "{\"usuarioId\":" + usuarioId + ", \"saldo\": 50.0}";
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.API_UTNGOLCOIN_URL + "/billeteras/usuario/" + usuarioId))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return response.body();
            } else {
                throw new RuntimeException("Error HTTP en obtenerBilletera: " + response.statusCode());
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Excepción en obtenerBilletera", e);
        }
    }

    public boolean enviarPrediccion(String jsonPrediccion) {
        if (ApiConfig.MOCK_MODE) {
            System.out.println("Mocking POST /predicciones: " + jsonPrediccion);
            return true; // Simula que la apuesta fue aceptada
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.API_UTNGOLCOIN_URL + "/predicciones"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPrediccion))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200 || response.statusCode() == 201) {
                return true;
            } else {
                throw new RuntimeException("Error HTTP en enviarPrediccion: " + response.statusCode());
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Excepción en enviarPrediccion", e);
        }
    }

    public boolean crearBilletera(Long usuarioId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.API_UTNGOLCOIN_URL + "/billeteras"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString("{\"usuarioId\":" + usuarioId + "}"))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200 || response.statusCode() == 201) {
                return true;
            } else {
                throw new RuntimeException("Error HTTP en crearBilletera: " + response.statusCode());
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Excepción en crearBilletera", e);
        }
    }

    public String obtenerTodasBilleteras() {
        if (ApiConfig.MOCK_MODE) {
            return "[" +
                "{\"usuarioId\": 101, \"saldo\": 250.5}," +
                "{\"usuarioId\": 102, \"saldo\": 10.0}," +
                "{\"usuarioId\": 103, \"saldo\": 900.0}," +
                "{\"usuarioId\": 104, \"saldo\": 0.0}," +
                "{\"usuarioId\": 105, \"saldo\": 45.0}" +
            "]";
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.API_UTNGOLCOIN_URL + "/billeteras"))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return response.body();
            } else {
                throw new RuntimeException("Error HTTP en obtenerTodasBilleteras: " + response.statusCode());
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Excepción en obtenerTodasBilleteras", e);
        }
    }

    public String obtenerHistorialPredicciones(Long usuarioId) {
        if (ApiConfig.MOCK_MODE) return "[]";
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.API_UTNGOLCOIN_URL + "/predicciones/usuario/" + usuarioId))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return response.body();
            } else {
                throw new RuntimeException("Error HTTP: " + response.statusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("Excepción al traer historial", e);
        }
    }


    public String obtenerHistorialTransacciones(Long usuarioId) {
        if (ApiConfig.MOCK_MODE) return "[]";
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.API_UTNGOLCOIN_URL + "/transacciones/usuario/" + usuarioId))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return response.body();
            } else if (response.statusCode() == 204) {
                return "[]";
            } else {
                throw new RuntimeException("Error HTTP: " + response.statusCode());
            }
        } catch (Exception e) {
            throw new RuntimeException("Excepción al traer transacciones", e);
        }
    }


    public boolean reclamarBonoBancarrota(Long usuarioId) {
        if (ApiConfig.MOCK_MODE) return true;
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.API_UTNGOLCOIN_URL + "/billeteras/usuario/" + usuarioId + "/bancarrota"))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() >= 200 && response.statusCode() < 300;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    public String obtenerRanking() {
        if (ApiConfig.MOCK_MODE) return "[]";
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.API_UTNGOLCOIN_URL + "/billeteras/ranking"))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return response.body();
            }
            return "[]";
        } catch (Exception e) {
            return "[]";
        }
    }

}
