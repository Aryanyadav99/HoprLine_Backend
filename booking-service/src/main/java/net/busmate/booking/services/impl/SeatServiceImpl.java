package net.busmate.booking.services.impl;

import net.busmate.booking.DTO.SeatResponseDTO;
import net.busmate.booking.entites.Seat;
import net.busmate.booking.repos.SeatRepository;
import net.busmate.booking.services.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

/**
 * Same logic as the monolith's SeatServiceImpl, with two adaptations:
 * - No BusScheduleRepository any more (Catalog owns schedules): seat rows
 *   are looked up by scheduleId, and "schedule not found" now means
 *   "no seats exist yet for this schedule" (seats are created by the
 *   ScheduleCreated consumer, D1K — check a few seconds after creating
 *   a schedule if the list is empty).
 * - lockSeat now also refuses a seat that is already booked or does not
 *   exist. The monolith only checked Redis, so a booked seat could be
 *   re-locked in Redis even though booking would later fail.
 */
@Service
public class SeatServiceImpl implements SeatService {

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public List<SeatResponseDTO> getSeatsByScheduleId(Long scheduleId) {
        List<Seat> seats = seatRepository.findByScheduleId(scheduleId);
        if (seats.isEmpty()) {
            throw new RuntimeException("Schedule not found");
        }

        return seats.stream().map(seat -> {
            String status = "AVAILABLE";
            if (seat.getIsBooked()) {
                status = "BOOKED";
            }
            String key = "seat_lock:" + scheduleId + ":" + seat.getSeatNumber();
            if (redisTemplate.hasKey(key)) {
                status = "LOCKED";
            }
            return new SeatResponseDTO(seat.getSeatNumber(), status);
        }).toList();
    }

    @Override
    public String lockSeat(Long scheduleId, Integer seatNumber, String sessionId) {
        Seat seat = seatRepository.findByScheduleIdAndSeatNumber(scheduleId, seatNumber)
                .orElseThrow(() -> new RuntimeException("Seat not found: " + seatNumber));
        if (Boolean.TRUE.equals(seat.getIsBooked())) {
            throw new RuntimeException("Seat already booked: " + seatNumber);
        }

        String key = "seat_lock:" + scheduleId + ":" + seatNumber;

        // Try to acquire lock (5-minute TTL, exactly as the monolith)
        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(key, sessionId, Duration.ofMinutes(5));

        if (Boolean.FALSE.equals(success)) {
            String lockedBy = redisTemplate.opsForValue().get(key);
            if (sessionId.equals(lockedBy)) {
                return "Seat already locked by you";
            }
            throw new RuntimeException("Seat already locked by another user");
        }
        return "Seat locked successfully";
    }
}
