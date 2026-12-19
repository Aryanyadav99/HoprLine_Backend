package net.busmate.booking.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.busmate.booking.entites.Seat;
import net.busmate.booking.repos.SeatRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Consumes ScheduleCreated events from Catalog (decision D1K) and creates
 * seats 1..totalSeats in Booking's DB.
 * Idempotent: Kafka delivers at-least-once, so if seats already exist for
 * this scheduleId (redelivery / duplicate event) the event is skipped.
 * A brand-new schedule and its seats therefore converge within a second
 * of the admin creating the schedule — this is eventual consistency, not
 * the monolith's same-transaction seat creation.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduleCreatedConsumer {

    private final SeatRepository seatRepository;

    @KafkaListener(topics = "schedule-created", groupId = "booking-service")
    public void onScheduleCreated(ScheduleCreatedEvent event) {
        if (seatRepository.existsByScheduleId(event.getScheduleId())) {
            log.info("Seats already exist for schedule {}, skipping duplicate event",
                    event.getScheduleId());
            return;
        }
        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= event.getTotalSeats(); i++) {
            Seat seat = new Seat();
            seat.setSeatNumber(i);
            seat.setScheduleId(event.getScheduleId());
            seat.setIsBooked(false);
            seats.add(seat);
        }
        seatRepository.saveAll(seats);
        log.info("Created {} seats for schedule {}", seats.size(), event.getScheduleId());
    }
}
