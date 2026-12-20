package edu.mlia.fleet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@SpringBootApplication
public class FleetApplication {
    public static void main(String[] args) { SpringApplication.run(FleetApplication.class, args); }

    @Configuration
    @EnableEurekaServer
    @Profile("registry")
    static class Registry {}
}
