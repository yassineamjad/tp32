package edu.mlia.fleet;
import org.springframework.data.jpa.repository.JpaRepository;
interface ClientRepo extends JpaRepository<Client,Long> {}
