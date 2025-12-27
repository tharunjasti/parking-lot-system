package com.parkinglot.payment;

import com.parkinglot.model.Ticket;

public interface PricingStrategy {
    double calculateFee(Ticket ticket);
}
