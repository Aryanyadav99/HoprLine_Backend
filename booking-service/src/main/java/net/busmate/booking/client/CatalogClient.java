package net.busmate.booking.client;

import lombok.RequiredArgsConstructor;
import net.busmate.booking.DTO.ScheduleInternalDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Booking -> Catalog . Fetches schedule existence + ticket
 * price for a booking. The caller's JWT cookie is forwarded by ClientConfig so Catalog's filter can authenticate the call.
 */
@Component
@RequiredArgsConstructor
public class CatalogClient {

    private final RestClient restClient;

    @Value("${app.clients.catalog-service-url:http://localhost:8082}")
    private String catalogServiceUrl;

    public ScheduleInternalDto getSchedule(Long scheduleId) {
        try {
            ScheduleInternalDto dto = restClient.get()
                    .uri(catalogServiceUrl + "/internal/schedules/{id}", scheduleId)
                    .retrieve()
                    .body(ScheduleInternalDto.class);
            if (dto == null) {
                throw new RuntimeException("Schedule not found: " + scheduleId);
            }
            return dto;
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().startsWith("Schedule not found")) {
                throw e;
            }
            throw new RuntimeException("Could not fetch schedule from Catalog Service: " + e.getMessage(), e);
        }
    }
}
