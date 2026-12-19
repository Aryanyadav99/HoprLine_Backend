package net.busmate.notification.kafka;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/** Local copy of Booking's BookingConfirmed event  */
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
