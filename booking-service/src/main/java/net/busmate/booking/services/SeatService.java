package net.busmate.booking.services;

import net.busmate.booking.DTO.SeatResponseDTO;

import java.util.List;

public interface SeatService {
    List<SeatResponseDTO> getSeatsByScheduleId(Long scheduleId);

    String lockSeat(Long scheduleId, Integer seatNumber, String sessionId);
}
