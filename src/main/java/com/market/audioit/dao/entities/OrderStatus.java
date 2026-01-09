package com.market.audioit.dao.entities;

public enum OrderStatus {
    PENDING,    // Order placed, waiting for admin review
    ACCEPTED,   // Admin accepted the order
    CANCELLED   // Customer cancelled the order
}
