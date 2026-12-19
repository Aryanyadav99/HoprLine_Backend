package net.busmate.booking.repos;

import net.busmate.booking.entites.Customer;
import net.busmate.booking.entites.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation,Long> {

}
