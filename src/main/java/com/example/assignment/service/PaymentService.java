package com.example.assignment.service;

import com.example.assignment.entity.Payment;
import com.example.assignment.entity.User;
import com.example.assignment.repository.PaymentRepository;
import com.example.assignment.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class PaymentService {

    private static final BigDecimal PAYMENT_AMOUNT = new BigDecimal("1.10");

    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;

    public PaymentService(UserRepository userRepository,
                          PaymentRepository paymentRepository) {
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public Payment makePayment(User user) {

        User lockedUser = userRepository.findByIdForUpdate(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (lockedUser.getBalance().compareTo(PAYMENT_AMOUNT) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        BigDecimal newBalance =
                lockedUser.getBalance().subtract(PAYMENT_AMOUNT);

        lockedUser.setBalance(newBalance);

        userRepository.save(lockedUser);

        Payment payment = new Payment(lockedUser, PAYMENT_AMOUNT);

        return paymentRepository.save(payment);
    }
}