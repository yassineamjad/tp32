package edu.mlia.fleet;
import jakarta.persistence.*;

@Entity
@Table(name = "fleet_cars")
class Car {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(nullable = false) String marque;
    @Column(nullable = false, unique = true) String matricule;
    @Column(nullable = false) Long clientId;
    protected Car() {}
}
