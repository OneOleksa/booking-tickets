package com.bookingTickets.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Event {
    private int id;
    private String title;
    private BigDecimal price;
    private int availableTickets;
}
