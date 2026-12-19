package net.busmate.booking.repos;

import net.busmate.booking.entites.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat,Long> {
    List<Seat> findByScheduleId(Long scheduleId);

    Optional<Seat> findByScheduleIdAndSeatNumber(Long scheduleId, Integer seatNo);

    boolean existsByScheduleId(Long scheduleId);
}
