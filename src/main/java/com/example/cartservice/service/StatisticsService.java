package com.example.cartservice.service;

import java.time.LocalDate;

import com.example.cartservice.persistence.model.ActionType;

public interface StatisticsService {

    Long getOfferSalesStatistics(String offerId, ActionType action, LocalDate fromDate, LocalDate toDate);
}
