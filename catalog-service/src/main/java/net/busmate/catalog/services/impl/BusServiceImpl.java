package net.busmate.catalog.services.impl;

import net.busmate.catalog.DTO.BusRequestDto;
import net.busmate.catalog.DTO.BusResponseDto;
import net.busmate.catalog.entites.Bus;
import net.busmate.catalog.repos.BusRepository;
import net.busmate.catalog.services.BusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BusServiceImpl implements BusService {

    @Autowired
    private BusRepository busRepository;

    @Override
    public BusResponseDto addBus(BusRequestDto busRequestDto) {
        // bus from dto
        Bus bus=mapToEntity(busRequestDto);
        // save bus to db
        Bus savedBus=busRepository.save(bus);
        // bus to dto
        return mapToDto(savedBus);
    }

    @Override
    public List<BusResponseDto> getAllBus() {
        List<Bus> buses = busRepository.findAll();
        return buses.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public BusResponseDto getBusById(Long id) {
        Bus bus = busRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bus not found"));

        return mapToDto(bus);
    }

    @Override
    public BusResponseDto updateBus(Long id, BusRequestDto dto) {
        Bus bus = busRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bus not found"));
        bus.setBusName(dto.getBusName());
        bus.setBusType(dto.getBusType());
        bus.setTotalSeat(dto.getTotalSeats());
        bus.setBusNumber(dto.getBusNumber());

        Bus updatedBus = busRepository.save(bus);

        return mapToDto(updatedBus);
    }

    @Override
    public void deleteBus(Long id) {
        if (!busRepository.existsById(id)) {
            throw new RuntimeException("Bus not found");
        }
        busRepository.deleteById(id);
    }

    private Bus mapToEntity(BusRequestDto dto) {
        Bus bus = new Bus();
        bus.setBusName(dto.getBusName());
        bus.setBusType(dto.getBusType());
        bus.setTotalSeat(dto.getTotalSeats());
        bus.setBusNumber(dto.getBusNumber());
        return bus;
    }
    private BusResponseDto mapToDto(Bus bus) {
        return new BusResponseDto(
                bus.getBusId(),
                bus.getBusName(),
                bus.getBusType(),
                bus.getTotalSeat(),
                bus.getBusNumber()
        );
    }
}
