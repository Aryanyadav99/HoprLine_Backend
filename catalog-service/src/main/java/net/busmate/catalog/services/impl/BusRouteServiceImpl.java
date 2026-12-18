package net.busmate.catalog.services.impl;

import net.busmate.catalog.DTO.BusRequestDto;
import net.busmate.catalog.DTO.BusResponseDto;
import net.busmate.catalog.DTO.RouteRequestDTO;
import net.busmate.catalog.DTO.RouteResponseDTO;
import net.busmate.catalog.entites.Bus;
import net.busmate.catalog.entites.BusRoute;
import net.busmate.catalog.models.ReservationApiException;
import net.busmate.catalog.repos.BusRepository;
import net.busmate.catalog.repos.BusRouteRepository;
import net.busmate.catalog.services.BusRouteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BusRouteServiceImpl implements BusRouteService {

    @Autowired
    private BusRouteRepository busRouteRepository;

    @Override
    public RouteResponseDTO addRoute(RouteRequestDTO routeRequestDTO) {
        BusRoute route=mapToEntity(routeRequestDTO);
        busRouteRepository.save(route);
        return mapToDto(route);
    }

    @Override
    public List<RouteResponseDTO> getAllBusRoutes() {
        List<BusRoute>routes=busRouteRepository.findAll();
        return routes.stream().map(this::mapToDto).toList();
    }


    @Override
    public RouteResponseDTO getRouteByCityFromAndCityTo(String cityFrom, String cityTo) {
        Optional<BusRoute>route= busRouteRepository.findByCityFromAndCityTo(cityFrom,cityTo);
        if(route.isEmpty()) {
            throw new ReservationApiException(HttpStatus.NOT_FOUND, "No Such Route Found");
        }
        return mapToDto(route.get());
    }
    private BusRoute mapToEntity(RouteRequestDTO dto) {
        BusRoute route=new BusRoute();
        route.setCityFrom(dto.getCityFrom());
        route.setCityTo(dto.getCityTo());
        route.setDistanceInKm(dto.getDistanceInKm());
        return route;
    }
    private RouteResponseDTO mapToDto(BusRoute route) {
        return new RouteResponseDTO(
                route.getRouteId(),
                route.getCityFrom(),
                route.getCityTo(),
                route.getDistanceInKm()
        );
    }
}
