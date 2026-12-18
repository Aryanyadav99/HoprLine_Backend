package net.busmate.catalog.controller;

import net.busmate.catalog.DTO.BusScheduleRequestDTO;
import net.busmate.catalog.DTO.BusScheduleResponseDTO;
import net.busmate.catalog.DTO.UserResponseDTO;
import net.busmate.catalog.entites.BusSchedule;
import net.busmate.catalog.models.ReservationApiException;
import net.busmate.catalog.models.ResponseModel;
import net.busmate.catalog.security.SecurityUtil;
import net.busmate.catalog.services.BusScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedule")
public class BusScheduleController {

    @Autowired
    private BusScheduleService busScheduleService;

    @Autowired
    private SecurityUtil securityUtil;


    private void validateAdmin() {
        UserResponseDTO currentUser = securityUtil.getCurrentUserDto();

        if (currentUser == null) {
            throw new ReservationApiException(HttpStatus.UNAUTHORIZED, "Login First");
        }

        if (!currentUser.isAdmin()) {
            throw new ReservationApiException(HttpStatus.FORBIDDEN, "You are not Admin");
        }
    }
    @PostMapping("/add")
    public ResponseModel<BusScheduleResponseDTO> addBusSchedule(
            @RequestBody BusScheduleRequestDTO busScheduleRequestDTO){
        validateAdmin();
        final BusScheduleResponseDTO scheduleDto=busScheduleService.addSchedule(busScheduleRequestDTO);
        return new ResponseModel<>(HttpStatus.OK.value(),"Schedule Saved" , scheduleDto);
    }

    @GetMapping("/all")
    public ResponseEntity<List<BusScheduleResponseDTO>> getAllSchedules(){
        validateAdmin();
        return ResponseEntity.ok(busScheduleService.getAllBusSchedules());
    }
    @GetMapping("/{query}")
    public ResponseEntity<List<BusScheduleResponseDTO>> getBusScheduleByRoute(@RequestParam String cityFrom,
                                                                                  @RequestParam String cityTo){
        return ResponseEntity.ok(busScheduleService.getSchedulesByRoute(cityFrom,cityTo));
    }
}
