package net.busmate.notification.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.busmate.notification.service.EmailService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;


@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final EmailService emailService;

    private final Set<String> processedEvents = ConcurrentHashMap.newKeySet();

    @KafkaListener(topics = "otp-requested", groupId = "notification-service",
            containerFactory = "otpKafkaListenerContainerFactory")
    public void onOtpRequested(OtpRequestedEvent event) {
        String dedupKey = "otp:" + event.getEmail() + ":" + event.getOtp();
        if (processedEvents.contains(dedupKey)) {
            log.info("Duplicate OTP event for {}, skipping", event.getEmail());
            return;
        }
        emailService.sendOtp(event.getEmail(), event.getOtp());
        // Mark processed only after a successful send: marking first meant
        // an SMTP failure + redelivery was skipped as a "duplicate" and
        // the email was lost.
        processedEvents.add(dedupKey);
        log.info("Sent OTP email to {} (purpose={})", event.getEmail(), event.getPurpose());
    }

    @KafkaListener(topics = "booking-confirmed", groupId = "notification-service",
            containerFactory = "bookingKafkaListenerContainerFactory")
    public void onBookingConfirmed(BookingConfirmedEvent event) {
        String dedupKey = "booking:" + event.getBookingId();
        if (processedEvents.contains(dedupKey)) {
            log.info("Duplicate BookingConfirmed event for booking {}, skipping", event.getBookingId());
            return;
        }
        emailService.sendBookingConfirmation(
                event.getPassengerEmail(),
                event.getPassengerName(),
                event.getBookingId(),
                event.getScheduleId(),
                event.getSeatNumbers() == null ? "" : event.getSeatNumbers().toString(),
                event.getTotalPrice());
        processedEvents.add(dedupKey);
        log.info("Sent booking confirmation email to {} for booking {}",
                event.getPassengerEmail(), event.getBookingId());
    }
}
