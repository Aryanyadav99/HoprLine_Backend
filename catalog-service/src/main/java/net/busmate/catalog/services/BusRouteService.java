package net.busmate.catalog.services;
import java.util.*;

import net.busmate.catalog.DTO.RouteRequestDTO;
import net.busmate.catalog.DTO.RouteResponseDTO;



public interface BusRouteService {
    RouteResponseDTO addRoute(RouteRequestDTO busRequestDto);
    List<RouteResponseDTO> getAllBusRoutes();

    RouteResponseDTO getRouteByCityFromAndCityTo(String cityFrom , String cityTo);
}
