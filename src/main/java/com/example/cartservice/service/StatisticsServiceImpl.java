package com.example.cartservice.service;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.cartservice.exception.InvalidDateRangeException;
import com.example.cartservice.persistence.model.ActionType;
import com.example.cartservice.persistence.repository.CartRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final CartRepository cartRepository;

    @Override
    @Transactional(readOnly = true)
    public Long getOfferSalesStatistics(String offerId, ActionType action, LocalDate fromDate, LocalDate toDate) {
        // Validate inputs
        if (fromDate == null || toDate == null) {
            throw new InvalidDateRangeException("Date range cannot be null");
        }
        if (fromDate.isAfter(toDate)) {
            throw new InvalidDateRangeException("Start date cannot be after end date");
        }

        // Convert LocalDate to LocalDateTime boundaries
        // Start of the 'from' day (00:00:00)
        LocalDateTime startDateTime = fromDate.atStartOfDay();

        // End of the 'to' day (23:59:59.999999999)
        LocalDateTime endDateTime = toDate.atTime(23, 59, 59, 999999999);

        return cartRepository.countSoldItemsByOfferAndAction(
                offerId,
                action,
                startDateTime,
                endDateTime);
    }
}
