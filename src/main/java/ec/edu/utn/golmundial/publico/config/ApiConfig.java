package ec.edu.utn.golmundial.publico.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.context.FacesContext;

import java.io.Serializable;

/**
 * Configuracion centralizada de acceso a las dos APIs backend
 * (Servicio de Estadisticas y Servicio UTNGolCoin).
 *
 * Orden de resolucion de cada valor:
 *   1. Variable de entorno / system property (util para Linux + WildFly con -D)
 *   2. context-param definido en web.xml
 *   3. Valor por defecto embebido
 *
 * Mientras "modoMock" este activo, los ApiClient devuelven datos simulados
 * (ver paquete service.impl.*Mock) en lugar de invocar la red, para poder
 * desarrollar el frontend sin depender de que las APIs ya esten desplegadas.
 */
@ApplicationScoped
public class ApiConfig implements Serializable {

    private static final String DEFAULT_ESTADISTICAS_URL = "http://localhost:8081/estadisticas-api/api";
    private static final String DEFAULT_GOLCOIN_URL = "http://localhost:8082/golcoin-api/api";

    public String getEstadisticasBaseUrl() {
        return resolver("API_ESTADISTICAS_URL", "api.estadisticas.baseUrl", DEFAULT_ESTADISTICAS_URL);
    }

    public String getGolcoinBaseUrl() {
        return resolver("API_GOLCOIN_URL", "api.golcoin.baseUrl", DEFAULT_GOLCOIN_URL);
    }

    public boolean isModoMock() {
        String valor = resolver("API_MODO_MOCK", "api.modoMock", "true");
        return Boolean.parseBoolean(valor);
    }

    private String resolver(String envVar, String contextParam, String valorPorDefecto) {
        String desdeEnv = System.getenv(envVar);
        if (desdeEnv != null && !desdeEnv.isBlank()) {
            return desdeEnv;
        }
        String desdeSystemProperty = System.getProperty(contextParam);
        if (desdeSystemProperty != null && !desdeSystemProperty.isBlank()) {
            return desdeSystemProperty;
        }
        FacesContext fc = FacesContext.getCurrentInstance();
        if (fc != null) {
            String desdeWebXml = fc.getExternalContext().getInitParameter(contextParam);
            if (desdeWebXml != null && !desdeWebXml.isBlank()) {
                return desdeWebXml;
            }
        }
        return valorPorDefecto;
    }
}
