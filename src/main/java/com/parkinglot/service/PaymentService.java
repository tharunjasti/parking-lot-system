package com.parkinglot.service;

import com.parkinglot.exception.PaymentException;
import com.parkinglot.model.*;
import com.parkinglot.payment.PricingStrategy;
import com.parkinglot.util.IdGenerator;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class PaymentService {
    private final PricingStrategy pricingStrategy;
    private final Map<String, Payment> payments;
    
    public PaymentService(PricingStrategy pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
        this.payments = new ConcurrentHashMap<>();
    }
    
    public double calculateFee(Ticket ticket) {
        return pricingStrategy.calculateFee(ticket);
    }
    
    public Payment processPayment(Ticket ticket, PaymentMethod method) {
        if (ticket.getPaymentStatus() == PaymentStatus.PAID) {
            throw new PaymentException("Ticket already paid");
        }
        
        double amount = calculateFee(ticket);
        String paymentId = IdGenerator.generatePaymentId();
        Payment payment = new Payment(paymentId, ticket, amount, method);
        
        // Simulate payment processing
        String transactionRef = "TXN-" + System.currentTimeMillis();
        payment.markSuccessful(transactionRef);
        
        payments.put(paymentId, payment);
        log.info("Payment processed: {} for ${}", paymentId, amount);
        
        return payment;
    }
    
    public Payment getPayment(String paymentId) {
        return payments.get(paymentId);
    }
}
