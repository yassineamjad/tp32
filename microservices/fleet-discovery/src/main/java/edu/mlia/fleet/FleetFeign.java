package edu.mlia.fleet;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "service-client", url = "${lab.client-url}")
interface FleetFeign {
    @GetMapping("/clients/{id}")
    Models.Person client(@PathVariable("id") long id);
}
