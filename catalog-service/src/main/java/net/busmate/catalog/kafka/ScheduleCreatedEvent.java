package net.busmate.catalog.kafka;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Published after a schedule is saved (decision D1K).
 * Consumed by Booking Service, which creates seats 1..totalSeats.
 * Topic: schedule-created. Key = scheduleId (ordering per schedule).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleCreatedEvent {
    private Long scheduleId;
    private Integer totalSeats;
    private Long busId;
}
