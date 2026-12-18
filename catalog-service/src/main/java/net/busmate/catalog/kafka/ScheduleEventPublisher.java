package net.busmate.catalog.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Publishes ScheduleCreated events to Booking Service (decision D1K).
 * Seats are created from this event, so a silently lost publish would
 * leave a schedule with no seats. Wait for the broker ack (max 5s) and
 * throw on failure so the caller can compensate (delete the schedule).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduleEventPublisher {

    public static final String TOPIC = "schedule-created";

    private final KafkaTemplate<String, ScheduleCreatedEvent> kafkaTemplate;

    public void publishScheduleCreated(ScheduleCreatedEvent event) {
        try {
            SendResult<String, ScheduleCreatedEvent> result = kafkaTemplate
                    .send(TOPIC, String.valueOf(event.getScheduleId()), event)
                    .get(5, TimeUnit.SECONDS);
            log.info("Published ScheduleCreated for schedule {} ({} seats, partition={}, offset={})",
                    event.getScheduleId(), event.getTotalSeats(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while publishing ScheduleCreated", e);
        } catch (ExecutionException | TimeoutException e) {
            log.error("Failed to publish ScheduleCreated for schedule {}",
                    event.getScheduleId(), e);
            throw new RuntimeException("Could not publish ScheduleCreated event", e);
        }
    }
}
