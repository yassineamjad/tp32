package edu.mlia.fleet;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile("client")
@RequestMapping("/clients")
class ClientsController {
    private final ClientRepo clients;
    private final RemoteFleet remote;
    ClientsController(ClientRepo clients, RemoteFleet remote) { this.clients = clients; this.remote = remote; }

    @GetMapping
    List<Models.Person> list() { return clients.findAll().stream().map(Models::view).toList(); }

    @GetMapping("/{id}")
    Models.Person get(@PathVariable long id) { return Models.view(require(id)); }

    @GetMapping("/{id}/cars")
    Models.PersonCars withCars(@PathVariable long id) {
        var client = get(id);
        var cars = remote.cars(id);
        return new Models.PersonCars(client, cars.orElseGet(() -> new Models.Vehicle[0]), cars.isEmpty());
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    Models.Person add(@Valid @RequestBody Models.PersonInput input) { return save(new Client(), input); }

    @PutMapping("/{id}")
    Models.Person update(@PathVariable long id, @Valid @RequestBody Models.PersonInput input) { return save(require(id), input); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) { clients.delete(require(id)); }

    private Models.Person save(Client client, Models.PersonInput input) {
        client.nom = input.nom(); client.age = input.age();
        return Models.view(clients.save(client));
    }

    private Client require(long id) {
        return clients.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
