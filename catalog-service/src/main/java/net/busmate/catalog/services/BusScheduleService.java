package net.busmate.catalog.services;

import net.busmate.catalog.DTO.BusScheduleRequestDTO;
import net.busmate.catalog.DTO.BusScheduleResponseDTO;
import net.busmate.catalog.entites.BusSchedule;

import java.util.List;

public interface BusScheduleService  {
    BusScheduleResponseDTO addSchedule(BusScheduleRequestDTO busScheduleRequestDTO);
    List<BusScheduleResponseDTO> getAllBusSchedules();

    List<BusScheduleResponseDTO> getSchedulesByRoute(String cityFrom, String cityTo);
}
