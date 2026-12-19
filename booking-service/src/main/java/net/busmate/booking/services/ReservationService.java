package net.busmate.booking.services;

import net.busmate.booking.DTO.ReservationRequestDto;
import net.busmate.booking.DTO.ReservationResponseDto;
import net.busmate.booking.entites.Reservation;

import java.util.List;

public interface ReservationService {

    ReservationResponseDto createReservation(ReservationRequestDto dto);
}
