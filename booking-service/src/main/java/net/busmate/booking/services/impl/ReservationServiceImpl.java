package net.busmate.booking.services.impl;

import jakarta.transaction.Transactional;
import net.busmate.booking.DTO.ReservationRequestDto;
import net.busmate.booking.DTO.ReservationResponseDto;
import net.busmate.booking.DTO.ScheduleInternalDto;
import net.busmate.booking.client.CatalogClient;
import net.busmate.booking.entites.*;
import net.busmate.booking.kafka.BookingConfirmedEvent;
import net.busmate.booking.kafka.BookingEventPublisher;
import net.busmate.booking.repos.*;
import net.busmate.booking.services.ReservationService;
import net.busmate.booking.util.ReservationStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Same booking logic as the monolith, adapted for microservices:
 * - User identity comes from the verified JWT :
 *   ReservationController sets dto.userId from the token subject, so
 *   Booking never calls Auth Service during a booking. Schedule + ticket
 *   price still come from CatalogClient over REST , because
 *   that data must be fresh.
 * - Reservation stores userId / scheduleId as plain ids ;
 *   Customer is still a @ManyToOne inside Booking.
 * - After the booking is saved, a BookingConfirmed event is published so Notification can email the passenger.
 * - Redis lock key, 5-min TTL, @Version optimistic locking and the
 *   lock-ownership check are unchanged from the monolith.
 */
@Service
public class ReservationServiceImpl implements ReservationService {

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CatalogClient catalogClient;

    @Autowired
    private BookingEventPublisher bookingEventPublisher;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Transactional
    @Override
    public ReservationResponseDto createReservation(ReservationRequestDto dto) {

        // 1. Fetch Schedule over REST (Catalog Service owns schedules/prices).
        //    No Auth call here: dto.userId already came from the verified JWT.
        ScheduleInternalDto schedule = catalogClient.getSchedule(dto.getScheduleId());

        int totalPrice = 0;
        List<Seat> bookedSeats = new ArrayList<>();
        for (Integer seatNo : dto.getSeatNumbers()) {

            String key = "seat_lock:" + dto.getScheduleId() + ":" + seatNo;

            String lockedBy = redisTemplate.opsForValue().get(key);

            // FINAL LOCK VALIDATION
            if (lockedBy == null || !lockedBy.equals(dto.getSessionId())) {
                throw new RuntimeException("Seat lock expired or not owned: " + seatNo);
            }

            Seat seat = seatRepository
                    .findByScheduleIdAndSeatNumber(dto.getScheduleId(), seatNo)
                    .orElseThrow(() -> new RuntimeException("Seat not found: " + seatNo));

            if (seat.getIsBooked()) {
                throw new RuntimeException("Seat already booked: " + seatNo);
            }

            // mark booked
            seat.setIsBooked(true);
            seatRepository.save(seat); // @Version safe

            redisTemplate.delete(key);

            bookedSeats.add(seat);
            totalPrice += schedule.getTicketPrice();
        }

        // 2. Create Customer
        Customer customer = new Customer();
        customer.setCustomerName(dto.getPassengerName());
        customer.setEmail(dto.getPassengerEmail());
        customer.setMobile(dto.getPassengerMobile());

        customerRepository.save(customer);

        // 3. Create Reservation
        Reservation reservation = new Reservation();
        reservation.setUserId(dto.getUserId());
        reservation.setCustomer(customer);
        reservation.setScheduleId(dto.getScheduleId());
        reservation.setSeats(bookedSeats);
        reservation.setTotalSeatBooked(bookedSeats.size());
        reservation.setTotalPrice(totalPrice);
        reservation.setStatus(ReservationStatus.CONFIRMED);

        Reservation saved = reservationRepository.save(reservation);

        // 4. Notify (async): Notification Service emails the passenger.
        bookingEventPublisher.publishBookingConfirmed(new BookingConfirmedEvent(
                saved.getReservationId(),
                dto.getUserId(),
                dto.getPassengerEmail(),
                dto.getPassengerName(),
                dto.getScheduleId(),
                dto.getSeatNumbers(),
                saved.getTotalPrice(),
                saved.getStatus().name()));

        // 5. Return DTO
        return new ReservationResponseDto(
                saved.getReservationId(),
                saved.getSeats().stream()
                        .map(seat -> String.valueOf(seat.getSeatNumber()))
                        .collect(Collectors.joining(",")),
                saved.getTotalPrice(),
                saved.getStatus().name(),
                saved.getCreatedAt()
        );
    }
}
