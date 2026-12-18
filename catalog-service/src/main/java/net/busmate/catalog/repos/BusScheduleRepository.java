package net.busmate.catalog.repos;

import jakarta.validation.constraints.NotNull;
import net.busmate.catalog.entites.Bus;
import net.busmate.catalog.entites.BusRoute;
import net.busmate.catalog.entites.BusSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface BusScheduleRepository extends JpaRepository<BusSchedule,Long> {
    Optional<List<BusSchedule>> findByBusRoute(BusRoute busRoute);
    boolean existsByBusAndBusRouteAndDepartureTime(Bus bus, BusRoute busRoute, java.time.LocalTime departureTime);

    boolean existsByBusAndBusRouteAndJourneyDateAndDepartureTime(Bus bus, BusRoute route, @NotNull LocalDate journeyDate, @NotNull LocalTime departureTime);
}
