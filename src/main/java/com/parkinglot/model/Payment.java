package com.parkinglot.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Payment {
    private final String paymentId;
    private final Ticket ticket;
    private final double amount;
    private final PaymentMethod method;
    private final LocalDateTime paymentTime;
    private PaymentStatus status;
    private String transactionReference;
    
    public Payment(String paymentId, Ticket ticket, double amount, PaymentMethod method) {
        this.paymentId = paymentId;
        this.ticket = ticket;
        this.amount = amount;
        this.method = method;
        this.paymentTime = LocalDateTime.now();
        this.status = PaymentStatus.PENDING;
    }
    
    public void markSuccessful(String transactionRef) {
        this.status = PaymentStatus.PAID;
        this.transactionReference = transactionRef;
        ticket.markPaid(amount);
    }
    
    public void markFailed() {
        this.status = PaymentStatus.FAILED;
    }
}
