package net.busmate.booking.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Infra-free test: the BookingConfirmed event must survive a JSON round trip. */
class BookingConfirmedEventJsonTest {

    @Test
    void eventSerializesAndDeserializes() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        BookingConfirmedEvent original = new BookingConfirmedEvent(
                7L, "user-1", "a@b.com", "Aryan", 12L, List.of(5, 6), 1000, "CONFIRMED");
        String json = mapper.writeValueAsString(original);
        BookingConfirmedEvent parsed = mapper.readValue(json, BookingConfirmedEvent.class);
        assertEquals(7L, parsed.getBookingId());
        assertEquals("a@b.com", parsed.getPassengerEmail());
        assertEquals(List.of(5, 6), parsed.getSeatNumbers());
        assertEquals(1000, parsed.getTotalPrice());
    }
}
