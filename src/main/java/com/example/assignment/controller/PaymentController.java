package com.example.assignment.controller;

import com.example.assignment.entity.Payment;
import com.example.assignment.entity.User;
import com.example.assignment.service.AuthService;
import com.example.assignment.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
public class PaymentController {

    private final AuthService authService;
    private final PaymentService paymentService;

    public PaymentController(AuthService authService,
                             PaymentService paymentService) {
        this.authService = authService;
        this.paymentService = paymentService;
    }

    @PostMapping("/payment")
    public ResponseEntity<?> payment(
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        String token = extractToken(authorization);

        if (token == null) {
            return ResponseEntity.status(401)
                    .body(new ErrorResponse("Authorization token is required"));
        }

        try {
            User user = authService.getUserByToken(token);

            Payment payment = paymentService.makePayment(user);

            return ResponseEntity.ok(
                    new PaymentResponse(
                            payment.getAmount(),
                            user.getBalance()
                    )
            );

        } catch (IllegalArgumentException e) {
            if (e.getMessage().equals("Invalid token")) {
                return ResponseEntity.status(401)
                        .body(new ErrorResponse(e.getMessage()));
            }

            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    private String extractToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }

        return authorization.substring(7);
    }

    public record PaymentResponse(
            BigDecimal amount,
            BigDecimal remainingBalance
    ) {
    }

    public record ErrorResponse(String error) {
    }
}