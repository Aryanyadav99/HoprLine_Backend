package net.busmate.auth.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Infra-free test: the OTP event must survive a JSON round trip (Kafka uses JSON). */
class OtpRequestedEventJsonTest {

    @Test
    void eventSerializesAndDeserializes() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        OtpRequestedEvent original = new OtpRequestedEvent("a@b.com", "123456", "REGISTRATION");
        String json = mapper.writeValueAsString(original);
        OtpRequestedEvent parsed = mapper.readValue(json, OtpRequestedEvent.class);
        assertEquals("a@b.com", parsed.getEmail());
        assertEquals("123456", parsed.getOtp());
        assertEquals("REGISTRATION", parsed.getPurpose());
    }
}
