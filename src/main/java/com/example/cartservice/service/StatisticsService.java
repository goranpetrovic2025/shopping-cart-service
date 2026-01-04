package com.example.cartservice.service;

import java.time.LocalDate;

import com.example.cartservice.persistence.model.ActionType;

public interface StatisticsService {

    /**
     * Calculates the number of items sold for a specific offer and action type 
     * within a given date range.
     *
     * @param offerId The identifier of the offer (e.g. "TV-PHILLIPS-55")
     * @param action The action type (ADD, MODIFY, DELETE)
     * @param fromDate The start date (inclusive)
     * @param toDate The end date (inclusive)
     * @return The count of sold items
     */
    Long getOfferSalesStatistics(String offerId, ActionType action, LocalDate fromDate, LocalDate toDate);
}
