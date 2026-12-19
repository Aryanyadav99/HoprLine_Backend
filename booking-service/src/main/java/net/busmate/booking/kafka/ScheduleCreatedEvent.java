package net.busmate.booking.kafka;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Local copy of Catalog's ScheduleCreated event (decision D2D). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleCreatedEvent {
    private Long scheduleId;
    private Integer totalSeats;
    private Long busId;
}
