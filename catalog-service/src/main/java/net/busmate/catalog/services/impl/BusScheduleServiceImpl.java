package net.busmate.catalog.services.impl;

import net.busmate.catalog.DTO.BusScheduleRequestDTO;
import net.busmate.catalog.DTO.BusScheduleResponseDTO;
import net.busmate.catalog.DTO.RouteRequestDTO;
import net.busmate.catalog.DTO.RouteResponseDTO;
import net.busmate.catalog.entites.Bus;
import net.busmate.catalog.entites.BusRoute;
import net.busmate.catalog.entites.BusSchedule;
import net.busmate.catalog.models.ReservationApiException;
import net.busmate.catalog.repos.BusRepository;
import net.busmate.catalog.repos.BusRouteRepository;
import net.busmate.catalog.repos.BusScheduleRepository;
import net.busmate.catalog.services.BusScheduleService;
import net.busmate.catalog.kafka.ScheduleCreatedEvent;
import net.busmate.catalog.kafka.ScheduleEventPublisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BusScheduleServiceImpl implements BusScheduleService {

    @Autowired
    private BusScheduleRepository busScheduleRepository;
    @Autowired
    private BusRepository busRepository;
    @Autowired
    private  BusRouteRepository routeRepository;
    @Autowired
    private BusRouteRepository busRouteRepository;
    @Autowired
    private ScheduleEventPublisher scheduleEventPublisher;

    @Override
    public BusScheduleResponseDTO addSchedule(BusScheduleRequestDTO busScheduleRequestDTO) throws  ReservationApiException {
        // find the bus
        Bus bus= busRepository.findById(busScheduleRequestDTO.getBusId())
                .orElseThrow(()->new ReservationApiException(HttpStatus.BAD_REQUEST,"Bus Not Found"));
        // find the route
        BusRoute route= busRouteRepository.findById(busScheduleRequestDTO.getRouteId())
                .orElseThrow(()->new ReservationApiException(HttpStatus.BAD_REQUEST,"Route Not Found"));
        // check arrival time is after departure time
        if(busScheduleRequestDTO.getArrivalTime().isBefore(busScheduleRequestDTO.getDepartureTime())) {
            throw new ReservationApiException(HttpStatus.BAD_REQUEST, "Arrival Time Must Be After Departure Time");
        }
        // check duplicate
        if(busScheduleRepository.existsByBusAndBusRouteAndJourneyDateAndDepartureTime(bus,route,busScheduleRequestDTO.getJourneyDate(),busScheduleRequestDTO.getDepartureTime())) {
            throw new ReservationApiException(HttpStatus.BAD_REQUEST, "Already Exist");
        }
        // create the schedule
        BusSchedule schedule=new BusSchedule();
        schedule.setBus(bus);
        schedule.setBusRoute(route);
        schedule.setDepartureTime(busScheduleRequestDTO.getDepartureTime());
        schedule.setArrivalTime(busScheduleRequestDTO.getArrivalTime());
        schedule.setJourneyDate(busScheduleRequestDTO.getJourneyDate());
        schedule.setTicketPrice(busScheduleRequestDTO.getTicketPrice());
        schedule.setDiscount(busScheduleRequestDTO.getDiscount());
        schedule.setProcessingFee(busScheduleRequestDTO.getProcessingFee());
        busScheduleRepository.save(schedule);

        // D1K: seats are NOT created here any more. Booking Service creates
        // seats 1..totalSeats when it consumes the ScheduleCreated event.
        // If publishing fails, delete the schedule again (compensation):
        // a seat-less schedule would also block re-creation through the
        // duplicate check above. Full fix for this dual-write is the
        // outbox pattern; this keeps the failure visible and recoverable.
        try {
            scheduleEventPublisher.publishScheduleCreated(
                    new ScheduleCreatedEvent(schedule.getScheduleId(), bus.getTotalSeat(), bus.getBusId()));
        } catch (RuntimeException e) {
            busScheduleRepository.delete(schedule);
            throw e;
        }

        return mapToDto(schedule);
    }

    @Override
    public List<BusScheduleResponseDTO> getAllBusSchedules() {
        List<BusSchedule> schedules= busScheduleRepository.findAll();
        return schedules.stream().map(this::mapToDto).toList();
    }

    @Override
    public List<BusScheduleResponseDTO> getSchedulesByRoute(String cityFrom, String cityTo) {
        Optional<BusRoute>route=busRouteRepository.findByCityFromAndCityTo(cityFrom,cityTo);
        if(route.isEmpty()) {
            throw new ReservationApiException(HttpStatus.NOT_FOUND, "Route Not Found");
        }
        BusRoute currRoute=route.get();
        Optional<List<BusSchedule>> schedules=busScheduleRepository.findByBusRoute(currRoute);
        if(schedules.isEmpty()) {
            throw new ReservationApiException(HttpStatus.NOT_FOUND, "No Schedules Found For This Route");
        }
        return schedules.get().stream().map(this::mapToDto).toList();
    }

    private  BusScheduleResponseDTO mapToDto(BusSchedule schedule) {
        return new BusScheduleResponseDTO(
                schedule.getScheduleId(),
                schedule.getBus().getBusId(),
                schedule.getBus().getBusName(),
                schedule.getBusRoute().getRouteId(),
                schedule.getBusRoute().getCityFrom(),
                schedule.getBusRoute().getCityTo(),
                schedule.getJourneyDate(),
                schedule.getDepartureTime(),
                schedule.getArrivalTime(),
                schedule.getTicketPrice(),
                schedule.getDiscount(),
                schedule.getProcessingFee()
        );
    }
}
