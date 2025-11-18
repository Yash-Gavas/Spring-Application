package com.booking.controller;

import com.booking.entity.Payment;
import com.booking.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    
    private final PaymentService paymentService;
    
    @PostMapping("/booking/{bookingId}")
    public ResponseEntity<Payment> createPayment(
            @PathVariable Long bookingId,
            Authentication authentication
    ) {
        Payment payment = paymentService.createPayment(bookingId, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(payment);
    }
    
    @PostMapping("/{id}/confirm")
    public ResponseEntity<Payment> confirmPayment(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(paymentService.confirmPayment(id, authentication.getName()));
    }
    
    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<Payment> getPaymentByBooking(
            @PathVariable Long bookingId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(paymentService.getPaymentByBookingId(bookingId, authentication.getName()));
    }
}
