package net.busmate.catalog.controller;

import lombok.RequiredArgsConstructor;
import net.busmate.catalog.DTO.ScheduleInternalDto;
import net.busmate.catalog.entites.BusSchedule;
import net.busmate.catalog.repos.BusScheduleRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Internal endpoint for Booking Service : schedule existence
 * + ticket price for a booking. Protected by the JWT filter like every
 * other endpoint; Booking forwards the caller's accessToken cookie.
 */
@RestController
@RequestMapping("/internal/schedules")
@RequiredArgsConstructor
public class InternalScheduleController {

    private final BusScheduleRepository busScheduleRepository;

    @GetMapping("/{id}")
    public ResponseEntity<ScheduleInternalDto> getSchedule(@PathVariable Long id) {
        return busScheduleRepository.findById(id)
                .map(this::toDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    private ScheduleInternalDto toDto(BusSchedule s) {
        return new ScheduleInternalDto(
                s.getScheduleId(),
                s.getBus().getBusId(),
                s.getBus().getBusName(),
                s.getBusRoute().getRouteId(),
                s.getBusRoute().getCityFrom(),
                s.getBusRoute().getCityTo(),
                s.getJourneyDate(),
                s.getDepartureTime(),
                s.getArrivalTime(),
                s.getTicketPrice(),
                s.getDiscount(),
                s.getProcessingFee());
    }
}
