package edu.mlia.fleet;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile("car")
@RequestMapping("/cars")
class CarsController {
    private final CarRepo cars;
    private final RemoteFleet remote;
    CarsController(CarRepo cars, RemoteFleet remote) { this.cars = cars; this.remote = remote; }

    @GetMapping
    List<Models.Vehicle> list() { return cars.findAll().stream().map(Models::view).toList(); }

    @GetMapping("/client/{id}")
    List<Models.Vehicle> forClient(@PathVariable long id) {
        return cars.findByClientId(id).stream().map(Models::view).toList();
    }

    @GetMapping("/{id}")
    Models.VehicleClient get(@PathVariable long id) {
        var car = require(id);
        var client = remote.client(car.clientId);
        return new Models.VehicleClient(Models.view(car), client.orElse(null), client.isEmpty());
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    Models.Vehicle add(@Valid @RequestBody Models.CarInput input) { return save(new Car(), input); }

    @PutMapping("/{id}")
    Models.Vehicle update(@PathVariable long id, @Valid @RequestBody Models.CarInput input) { return save(require(id), input); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) { cars.delete(require(id)); }

    private Models.Vehicle save(Car car, Models.CarInput input) {
        car.marque = input.marque(); car.matricule = input.matricule(); car.clientId = input.clientId();
        try {
            return Models.view(cars.saveAndFlush(car));
        } catch (DataIntegrityViolationException duplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Matricule déjà utilisé.");
        }
    }

    private Car require(long id) {
        return cars.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
