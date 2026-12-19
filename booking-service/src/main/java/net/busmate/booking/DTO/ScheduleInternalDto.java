package net.busmate.booking.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

/** Local copy of Catalog's internal schedule view (decision D2D). */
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
