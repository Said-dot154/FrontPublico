package ec.edu.utn.golmundial.publico.config;

import ec.edu.utn.golmundial.publico.service.EstadisticasApiClient;
import ec.edu.utn.golmundial.publico.service.UtnGolCoinApiClient;
import ec.edu.utn.golmundial.publico.service.impl.EstadisticasApiClientMock;
import ec.edu.utn.golmundial.publico.service.impl.EstadisticasApiClientRest;
import ec.edu.utn.golmundial.publico.service.impl.UtnGolCoinApiClientMock;
import ec.edu.utn.golmundial.publico.service.impl.UtnGolCoinApiClientRest;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;

import java.util.concurrent.TimeUnit;

/**
 * Fabrica los clientes de las dos APIs backend, eligiendo automaticamente
 * entre la implementacion simulada (mock) y la implementacion REST real,
 * segun ApiConfig.isModoMock(). Este es el UNICO lugar del proyecto que
 * hay que tocar cuando las APIs reales queden desplegadas: basta con
 * poner api.modoMock=false en web.xml (o la variable de entorno
 * API_MODO_MOCK=false) y no hace falta cambiar ningun Managed Bean.
 */
@ApplicationScoped
public class ApiClientProducer {

    @Inject
    private ApiConfig apiConfig;

    private Client jaxRsClient;

    @Produces
    @ApplicationScoped
    public EstadisticasApiClient produceEstadisticasApiClient() {
        if (apiConfig.isModoMock()) {
            return new EstadisticasApiClientMock();
        }
        return new EstadisticasApiClientRest(getOrCreateClient(), apiConfig.getEstadisticasBaseUrl());
    }

    @Produces
    @ApplicationScoped
    public UtnGolCoinApiClient produceUtnGolCoinApiClient() {
        if (apiConfig.isModoMock()) {
            return new UtnGolCoinApiClientMock();
        }
        return new UtnGolCoinApiClientRest(getOrCreateClient(), apiConfig.getGolcoinBaseUrl());
    }

    private Client getOrCreateClient() {
        if (jaxRsClient == null) {
            jaxRsClient = ClientBuilder.newBuilder()
                    .connectTimeout(5, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS)
                    .build();
        }
        return jaxRsClient;
    }

    @PreDestroy
    public void cerrarClienteHttp() {
        if (jaxRsClient != null) {
            jaxRsClient.close();
        }
    }
}
