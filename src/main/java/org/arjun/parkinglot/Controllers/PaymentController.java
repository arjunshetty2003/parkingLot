package org.arjun.parkinglot.Controllers;

import org.arjun.parkinglot.DTO.InitiatePaymentRequest;
import org.arjun.parkinglot.DTO.PaymentResponse;
import org.arjun.parkinglot.Services.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> initiatePayment(
            @RequestBody InitiatePaymentRequest request) {

        PaymentResponse response = paymentService.initiatePayment(
                request.ticketId(),
                request.paymentMethod()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPayment(
            @PathVariable Long paymentId) {

        return ResponseEntity.ok(
                paymentService.getPayment(paymentId)
        );
    }

    @PostMapping("/{paymentId}/confirm")
    public ResponseEntity<Void> confirmPayment(
            @PathVariable Long paymentId) {

        paymentService.confirmPayment(paymentId);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{paymentId}/fail")
    public ResponseEntity<Void> failPayment(
            @PathVariable Long paymentId) {

        paymentService.failPayment(paymentId);

        return ResponseEntity.noContent().build();
    }
}
