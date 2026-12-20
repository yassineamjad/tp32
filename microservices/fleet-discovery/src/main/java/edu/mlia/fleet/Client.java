package edu.mlia.fleet;
import jakarta.persistence.*;

@Entity
@Table(name = "fleet_clients")
class Client {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(nullable = false) String nom;
    @Column(nullable = false) int age;
    protected Client() {}
}
