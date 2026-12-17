package net.busmate.auth.kafka;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Published by Auth when an OTP email must be sent (registration,
 * resend-otp, forgot-password). Consumed by Notification Service.
 * Topic: otp-requested
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OtpRequestedEvent {
    private String email;
    private String otp;
    /** REGISTRATION or PASSWORD_RESET */
    private String purpose;
}
