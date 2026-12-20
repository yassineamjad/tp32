package edu.mlia.fleet;

import java.time.Duration;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

@Service
class RemoteFleet {
    private final RestTemplate discovered;
    private final RestTemplate direct;
    private final WebClient discoveredWeb;
    private final WebClient directWeb = WebClient.create();
    private final FleetFeign clients;
    private final CarsFeign cars;
    private final String mode;
    private final String clientBase;
    private final String carBase;

    RemoteFleet(@Qualifier("loadBalancedRestTemplate") RestTemplate discovered,
                @Qualifier("directRestTemplate") RestTemplate direct, WebClient.Builder loadBalancedWebClient,
                FleetFeign clients, CarsFeign cars, @Value("${lab.client}") String mode,
                @Value("${lab.client-url}") String clientBase, @Value("${lab.car-url}") String carBase) {
        this.discovered = discovered;
        this.direct = direct;
        this.discoveredWeb = loadBalancedWebClient.build();
        this.clients = clients;
        this.cars = cars;
        this.mode = mode;
        this.clientBase = clientBase;
        this.carBase = carBase;
        if (!java.util.Set.of("resttemplate","webclient","feign").contains(mode))
            throw new IllegalArgumentException("HTTP_CLIENT doit valoir resttemplate, webclient ou feign.");
    }

    Optional<Models.Person> client(long id) {
        return mode.equals("feign") ? safe(() -> clients.client(id)) :
                call(clientBase, "service-client", "/clients/" + id, Models.Person.class);
    }

    Optional<Models.Vehicle[]> cars(long id) {
        return mode.equals("feign") ? safe(() -> cars.cars(id)) :
                call(carBase, "service-car", "/cars/client/" + id, Models.Vehicle[].class);
    }

    private <T> Optional<T> call(String explicit, String service, String path, Class<T> type) {
        boolean local = !explicit.isBlank();
        String url = (local ? explicit : "http://" + service) + path;
        return safe(() -> {
            if (mode.equals("resttemplate")) return (local ? direct : discovered).getForObject(url, type);
            return (local ? directWeb : discoveredWeb).get().uri(url).retrieve().bodyToMono(type)
                    .timeout(Duration.ofSeconds(2)).block();
        });
    }

    private static <T> Optional<T> safe(java.util.function.Supplier<T> request) {
        try {
            return Optional.ofNullable(request.get());
        } catch (org.springframework.web.client.RestClientException
                 | org.springframework.web.reactive.function.client.WebClientException
                 | feign.FeignException | IllegalStateException failedConnection) {
            return Optional.empty();
        } catch (RuntimeException failure) {
            if (failure.getCause() instanceof java.util.concurrent.TimeoutException) return Optional.empty();
            throw failure;
        }
    }
}
