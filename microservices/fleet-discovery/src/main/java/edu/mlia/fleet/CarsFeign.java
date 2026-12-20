package edu.mlia.fleet;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "service-car", url = "${lab.car-url}")
interface CarsFeign {
    @GetMapping("/cars/client/{id}")
    Models.Vehicle[] cars(@PathVariable("id") long id);
}
