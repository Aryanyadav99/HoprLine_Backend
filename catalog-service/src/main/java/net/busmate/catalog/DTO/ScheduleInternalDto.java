package net.busmate.catalog.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

/** What Booking Service gets from GET /internal/schedules/{id} (decision 3A). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleInternalDto {
    private Long scheduleId;
    private Long busId;
    private String busName;
    private Long routeId;
    private String cityFrom;
    private String cityTo;
    private LocalDate journeyDate;
    private LocalTime departureTime;
    private LocalTime arrivalTime;
    private Integer ticketPrice;
    private Integer discount;
    private Integer processingFee;
}
