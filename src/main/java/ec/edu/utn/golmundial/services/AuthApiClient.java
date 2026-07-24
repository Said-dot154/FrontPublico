package ec.edu.utn.golmundial.services;

import ec.edu.utn.golmundial.config.ApiConfig;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class AuthApiClient {
    private final HttpClient httpClient;

    public AuthApiClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public String login(String jsonCredentials) {
        if (ApiConfig.MOCK_MODE) {
            return "{\"token\":\"mock-token-123\", \"usuarioId\":101, \"rol\":\"USER\"}";
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.API_ESTADISTICAS_URL + "/Auth/login"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonCredentials))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return response.body();
            } else {
                throw new RuntimeException("Error HTTP en login: " + response.statusCode());
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Excepción en login", e);
        }
    }

    public String register(String jsonRegister) {
        if (ApiConfig.MOCK_MODE) {
            return "{\"token\":\"mock-token-456\", \"usuarioId\":101, \"rol\":\"USER\"}";
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.API_ESTADISTICAS_URL + "/Auth/register"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonRegister))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return response.body();
            } else {
                throw new RuntimeException("Error HTTP en register: " + response.statusCode());
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Excepción en register", e);
        }
    }
}
