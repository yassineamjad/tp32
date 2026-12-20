package edu.mlia.fleet;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
interface CarRepo extends JpaRepository<Car,Long> {
    List<Car> findByClientId(long clientId);
}
