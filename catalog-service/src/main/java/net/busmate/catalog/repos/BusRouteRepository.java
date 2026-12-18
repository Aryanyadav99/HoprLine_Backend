package net.busmate.catalog.repos;
import net.busmate.catalog.entites.BusRoute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BusRouteRepository extends JpaRepository<BusRoute,Long> {
    Optional<BusRoute>  findByCityFromAndCityTo(String cityFrom,String cityTo);

}
