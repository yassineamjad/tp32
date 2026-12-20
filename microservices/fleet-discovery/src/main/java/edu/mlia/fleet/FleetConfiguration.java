package edu.mlia.fleet;

import java.time.Duration;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@EnableFeignClients
class FleetConfiguration {
    @Bean @LoadBalanced
    RestTemplate loadBalancedRestTemplate() { return directRestTemplate(); }

    @Bean
    RestTemplate directRestTemplate() {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(700));
        factory.setReadTimeout(Duration.ofMillis(1000));
        return new RestTemplate(factory);
    }

    @Bean @LoadBalanced
    WebClient.Builder loadBalancedWebClient() { return WebClient.builder(); }
}
