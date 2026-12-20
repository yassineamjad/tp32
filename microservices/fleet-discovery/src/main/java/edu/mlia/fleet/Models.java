package edu.mlia.fleet;

import jakarta.validation.constraints.*;

final class Models {
    record PersonInput(@NotBlank String nom, @Min(0) @Max(130) int age) {}
    record CarInput(@NotBlank String marque, @NotBlank String matricule, @NotNull @Positive Long clientId) {}
    record Person(long id, String nom, int age) {}
    record Vehicle(long id, String marque, String matricule, long clientId) {}
    record PersonCars(Person client, Vehicle[] cars, boolean carsUnavailable) {}
    record VehicleClient(Vehicle voiture, Person client, boolean clientUnavailable) {}

    static Person view(Client row) { return new Person(row.id, row.nom, row.age); }
    static Vehicle view(Car row) { return new Vehicle(row.id, row.marque, row.matricule, row.clientId); }

    private Models() {}
}
