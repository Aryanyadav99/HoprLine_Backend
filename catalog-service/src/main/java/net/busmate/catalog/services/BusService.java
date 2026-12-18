package net.busmate.catalog.services;
import java.util.*;

import net.busmate.catalog.DTO.BusRequestDto;
import net.busmate.catalog.DTO.BusResponseDto;

import jakarta.validation.Valid;

public interface BusService {
    BusResponseDto addBus(BusRequestDto busRequestDto);
    List<BusResponseDto> getAllBus();

    BusResponseDto getBusById(Long id);

    void deleteBus(Long id);

    BusResponseDto updateBus(Long id, @Valid BusRequestDto requestDto);
}
