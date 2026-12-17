package net.busmate.auth.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Publishes OTP events to Notification Service (decision 5A).
 *
 * kafkaTemplate.send() is asynchronous: it returns a future immediately,
 * before the broker has accepted anything. For OTP that is not good
 * enough -- if the publish silently failed, the API would say "OTP sent"
 * and no email would ever arrive. So we wait (max 5s) for the broker ack
 * and throw on failure; the caller then returns an error and the user can
 * hit resend-otp. The email itself is still sent asynchronously by
 * Notification Service.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OtpEventPublisher {

    public static final String TOPIC = "otp-requested";

    private final KafkaTemplate<String, OtpRequestedEvent> kafkaTemplate;

    public void publishOtpRequested(OtpRequestedEvent event) {
        try {
            // Key = email so OTPs for the same user stay ordered in one partition.
            SendResult<String, OtpRequestedEvent> result = kafkaTemplate
                    .send(TOPIC, event.getEmail(), event)
                    .get(5, TimeUnit.SECONDS);
            log.info("Published OtpRequested for {} (purpose={}, partition={}, offset={})",
                    event.getEmail(), event.getPurpose(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while queueing OTP email", e);
        } catch (ExecutionException | TimeoutException e) {
            // Note: on timeout the producer may still deliver later; the
            // consumer dedups on email+otp, so a duplicate is harmless.
            log.error("Failed to queue OTP email for {}", event.getEmail(), e);
            throw new RuntimeException("Could not queue OTP email, please try resend", e);
        }
    }
}
