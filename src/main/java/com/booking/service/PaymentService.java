package com.booking.service;

import com.booking.entity.Booking;
import com.booking.entity.Payment;
import com.booking.repository.BookingRepository;
import com.booking.repository.PaymentRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final EmailService emailService;
    
    @Value("${application.stripe.api-key}")
    private String stripeApiKey;
    
    @PostConstruct
    public void init() {
        if (stripeApiKey != null && !stripeApiKey.isEmpty()) {
            Stripe.apiKey = stripeApiKey;
        }
    }
    
    @Transactional
    public Payment createPayment(Long bookingId, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        if (!booking.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("You are not authorized to make payment for this booking");
        }
        
        if (paymentRepository.findByBookingId(bookingId).isPresent()) {
            throw new RuntimeException("Payment already exists for this booking");
        }
        
        Payment payment = Payment.builder()
                .booking(booking)
                .amount(booking.getTotalPrice())
                .status(Payment.PaymentStatus.PENDING)
                .paymentMethod(Payment.PaymentMethod.STRIPE)
                .transactionId(UUID.randomUUID().toString())
                .build();
        
        if (stripeApiKey != null && !stripeApiKey.isEmpty()) {
            try {
                PaymentIntent paymentIntent = createStripePaymentIntent(booking);
                payment.setStripePaymentIntentId(paymentIntent.getId());
            } catch (Exception e) {
                payment.setStatus(Payment.PaymentStatus.FAILED);
                payment.setFailureReason(e.getMessage());
            }
        }
        
        return paymentRepository.save(payment);
    }
    
    private PaymentIntent createStripePaymentIntent(Booking booking) throws StripeException {
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(booking.getTotalPrice().multiply(java.math.BigDecimal.valueOf(100)).longValue())
                .setCurrency("usd")
                .setDescription("Booking for " + booking.getProperty().getName())
                .build();
        
        return PaymentIntent.create(params);
    }
    
    @Transactional
    public Payment confirmPayment(Long paymentId, String userEmail) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        
        if (!payment.getBooking().getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("You are not authorized to confirm this payment");
        }
        
        payment.setStatus(Payment.PaymentStatus.COMPLETED);
        payment = paymentRepository.save(payment);
        
        Booking booking = payment.getBooking();
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        bookingRepository.save(booking);
        
        emailService.sendPaymentConfirmation(
                booking.getUser().getEmail(),
                payment.getAmount().toString(),
                payment.getTransactionId()
        );
        
        emailService.sendBookingConfirmation(
                booking.getUser().getEmail(),
                booking.getProperty().getName(),
                booking.getConfirmationCode()
        );
        
        return payment;
    }
    
    public Payment getPaymentByBookingId(Long bookingId, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        if (!booking.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("You are not authorized to view this payment");
        }
        
        return paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Payment not found for this booking"));
    }
}
