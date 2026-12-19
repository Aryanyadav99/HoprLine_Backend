package net.busmate.booking.kafka;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Published after a reservation is saved (decision 5A).
 * Consumed by Notification Service to email the passenger.
 * Topic: booking-confirmed. Key = bookingId (ordering per booking).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookingConfirmedEvent {
    private Long bookingId;
    private String userId;
    private String passengerEmail;
    private String passengerName;
    private Long scheduleId;
    private List<Integer> seatNumbers;
    private Integer totalPrice;
    private String status;
}
