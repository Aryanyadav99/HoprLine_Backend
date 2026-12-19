package net.busmate.booking.entites;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "seat",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "unique_seat_per_schedule",
                        columnNames = {"schedule_id", "seat_number"}
                )
        }
)

public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Cross-service reference: Catalog owns BusSchedule, so Booking stores
    // only the schedule id (decision 1A — no cross-service JPA joins).
    @Column(name = "schedule_id", nullable = false)
    private Long scheduleId;

    @Column(name = "seat_number", nullable = false)
    private Integer seatNumber;

    private Boolean isBooked = false;

    @Version  // help to handle concurrent booking (optimistic locking)
    private Long version;
}
