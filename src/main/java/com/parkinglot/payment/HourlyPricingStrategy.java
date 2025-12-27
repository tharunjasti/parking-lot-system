package com.parkinglot.payment;

import com.parkinglot.model.Ticket;
import com.parkinglot.util.DateTimeUtil;

public class HourlyPricingStrategy implements PricingStrategy {
    private static final int GRACE_PERIOD_MINUTES = 15;
    private static final double DAILY_MAX = 100.0;
    private static final double WEEKEND_MULTIPLIER = 1.5;
    
    @Override
    public double calculateFee(Ticket ticket) {
        long minutes = ticket.getParkingDurationMinutes();
        
        // Grace period
        if (minutes <= GRACE_PERIOD_MINUTES) {
            return 0.0;
        }
        
        // Calculate hours (round up)
        long hours = ((minutes - GRACE_PERIOD_MINUTES) / 60) + 1;
        
        // Base fee from spot type
        double baseFee = ticket.getSpot().getType().getHourlyRate();
        double totalFee = hours * baseFee;
        
        // Apply daily cap
        totalFee = Math.min(totalFee, DAILY_MAX);
        
        // Weekend surcharge
        if (DateTimeUtil.isWeekend(ticket.getEntryTime())) {
            totalFee *= WEEKEND_MULTIPLIER;
        }
        
        return totalFee;
    }
}
