package net.busmate.catalog.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Infra-free test: the ScheduleCreated event must survive a JSON round trip. */
class ScheduleCreatedEventJsonTest {

    @Test
    void eventSerializesAndDeserializes() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        ScheduleCreatedEvent original = new ScheduleCreatedEvent(12L, 40, 3L);
        String json = mapper.writeValueAsString(original);
        ScheduleCreatedEvent parsed = mapper.readValue(json, ScheduleCreatedEvent.class);
        assertEquals(12L, parsed.getScheduleId());
        assertEquals(40, parsed.getTotalSeats());
        assertEquals(3L, parsed.getBusId());
    }
}
