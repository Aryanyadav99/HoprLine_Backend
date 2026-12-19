package net.busmate.booking.controller;

import net.busmate.booking.DTO.ReservationRequestDto;
import net.busmate.booking.DTO.ReservationResponseDto;
import net.busmate.booking.DTO.UserResponseDTO;
import net.busmate.booking.models.ReservationApiException;
import net.busmate.booking.security.SecurityUtil;
import net.busmate.booking.services.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;
    @Autowired
    private SecurityUtil securityUtil;

    private void validateUser() {
        UserResponseDTO currentUser = securityUtil.getCurrentUserDto();

        if (currentUser == null) {
            throw new ReservationApiException(HttpStatus.UNAUTHORIZED, "Login First");
        }
    }

    @PostMapping
    public ResponseEntity<ReservationResponseDto> createReservation(
            @RequestBody ReservationRequestDto dto) {
        validateUser();
        // Monolith loaded the User entity here; Booking has no User table,
        // so the user id comes from the verified JWT (decision 4A).
        dto.setUserId(securityUtil.getCurrentUserId());
        return ResponseEntity.ok(
                reservationService.createReservation(dto)
        );
    }
}
