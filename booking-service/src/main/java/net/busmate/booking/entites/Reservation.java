package net.busmate.booking.entites;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.busmate.booking.util.ReservationStatus;
import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "reservation")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reservationId;

    // Cross-service references stored as plain ids (decision 1A):
    // the User lives in Auth, the BusSchedule in Catalog.
    @Column(name = "user_id", nullable = false)
    private String userId;

    //MANY reservations -> ONE customer (same service / same DB)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "bus_schedule_id", nullable = false)
    private Long scheduleId;

    // MANY reservations -> MANY seats
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "reservation_seat",
            joinColumns = @JoinColumn(name = "reservation_id"),
            inverseJoinColumns = @JoinColumn(name = "seat_id")
    )
    private List<Seat> seats;

    @Column(nullable = false)
    private Integer totalSeatBooked;

    @Column(nullable = false)
    private Integer totalPrice;

    //  ENUM (GOOD)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status;

    // Auto timestamp
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}