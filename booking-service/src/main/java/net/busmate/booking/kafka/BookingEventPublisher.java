package net.busmate.booking.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes BookingConfirmed events to Notification Service (decision 5A).
 * Unlike OTP/schedule events this one only triggers a confirmation email,
 * so a publish failure must NOT fail or roll back the booking itself.
 * It is still logged as an error (previously failures were completely
 * silent and the log falsely claimed "Published").
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BookingEventPublisher {

    public static final String TOPIC = "booking-confirmed";

    private final KafkaTemplate<String, BookingConfirmedEvent> kafkaTemplate;

    public void publishBookingConfirmed(BookingConfirmedEvent event) {
        kafkaTemplate.send(TOPIC, String.valueOf(event.getBookingId()), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish BookingConfirmed for booking {} "
                                        + "(booking itself is confirmed, only the email is lost)",
                                event.getBookingId(), ex);
                    } else {
                        log.info("Published BookingConfirmed for booking {} (partition={}, offset={})",
                                event.getBookingId(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
