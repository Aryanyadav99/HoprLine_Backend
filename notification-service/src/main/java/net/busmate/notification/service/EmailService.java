package net.busmate.notification.service;

public interface EmailService {
    void sendOtp(String email, String otp);

    void sendBookingConfirmation(String email, String passengerName, Long bookingId,
                                 Long scheduleId, String seatNumbers, Integer totalPrice);
}
