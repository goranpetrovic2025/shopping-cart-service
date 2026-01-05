package com.example.cartservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.cartservice.exception.InvalidDateRangeException;
import com.example.cartservice.persistence.model.ActionType;
import com.example.cartservice.persistence.repository.CartRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("StatisticsServiceImpl Unit Tests")
class StatisticsServiceImplTest {

    @Mock
    private CartRepository cartRepository;

    @InjectMocks
    private StatisticsServiceImpl statisticsService;

    private String offerId;
    private ActionType action;
    private LocalDate fromDate;
    private LocalDate toDate;

    @BeforeEach
    void setUp() {
        offerId = "offerTv";
        action = ActionType.ADD;
        fromDate = LocalDate.of(2025, 1, 1);
        toDate = LocalDate.of(2025, 12, 31);
    }


    @Nested
    @DisplayName("getOfferSalesStatistics()")
    class GetOfferSalesStatisticsTests {

        @Test
        @DisplayName("return count when statistics exist")
        void testGetOfferSalesStatistics_WithValidDateRange_ReturnsCount() {
            Long expectedCount = 42L;
            when(cartRepository.countSoldItemsByOfferAndAction(
                    eq(offerId),
                    eq(action),
                    any(LocalDateTime.class),
                    any(LocalDateTime.class)))
                    .thenReturn(expectedCount);

            Long result = statisticsService.getOfferSalesStatistics(offerId, action, fromDate, toDate);

            assertThat(result).isEqualTo(expectedCount);
            verify(cartRepository).countSoldItemsByOfferAndAction(
                    eq(offerId),
                    eq(action),
                    any(LocalDateTime.class),
                    any(LocalDateTime.class));
        }

        @Test
        @DisplayName("return zero when no results found")
        void testGetOfferSalesStatistics_WithNoResults_ReturnsZero() {
            when(cartRepository.countSoldItemsByOfferAndAction(
                    eq(offerId),
                    eq(action),
                    any(LocalDateTime.class),
                    any(LocalDateTime.class)))
                    .thenReturn(0L);

            Long result = statisticsService.getOfferSalesStatistics(offerId, action, fromDate, toDate);

            assertThat(result).isZero();
        }

        @Test
        @DisplayName("handle same from and to date")
        void testGetOfferSalesStatistics_WithSameFromAndToDate_ReturnsCountForSingleDay() {
            LocalDate singleDate = LocalDate.of(2025, 6, 15);
            Long expectedCount = 5L;

            when(cartRepository.countSoldItemsByOfferAndAction(
                    eq(offerId),
                    eq(action),
                    any(LocalDateTime.class),
                    any(LocalDateTime.class)))
                    .thenReturn(expectedCount);

            Long result = statisticsService.getOfferSalesStatistics(offerId, action, singleDate, singleDate);

            assertThat(result).isEqualTo(expectedCount);
        }

        @Test
        @DisplayName("return different counts for different action types")
        void testGetOfferSalesStatistics_WithDifferentActionTypes_ReturnsDifferentCounts() {
            Long addCount = 10L;
            Long modifyCount = 5L;

            when(cartRepository.countSoldItemsByOfferAndAction(
                    eq(offerId),
                    eq(ActionType.ADD),
                    any(LocalDateTime.class),
                    any(LocalDateTime.class)))
                    .thenReturn(addCount);

            when(cartRepository.countSoldItemsByOfferAndAction(
                    eq(offerId),
                    eq(ActionType.MODIFY),
                    any(LocalDateTime.class),
                    any(LocalDateTime.class)))
                    .thenReturn(modifyCount);

            Long addResult = statisticsService.getOfferSalesStatistics(offerId, ActionType.ADD, fromDate, toDate);
            Long modifyResult = statisticsService.getOfferSalesStatistics(offerId, ActionType.MODIFY, fromDate, toDate);

            assertThat(addResult).isEqualTo(addCount);
            assertThat(modifyResult).isEqualTo(modifyCount);
            assertThat(addResult).isNotEqualTo(modifyResult);
        }
        
        @Test
        @DisplayName("throw exception when fromDate is null")
        void testGetOfferSalesStatistics_WithNullFromDate_ThrowsInvalidDateRangeException() {
            assertThatThrownBy(() -> statisticsService.getOfferSalesStatistics(offerId, action, null, toDate))
                    .isInstanceOf(InvalidDateRangeException.class)
                    .hasMessageContaining("Date range cannot be null");
        }

        @Test
        @DisplayName("throw exception when toDate is null")
        void testGetOfferSalesStatistics_WithNullToDate_ThrowsInvalidDateRangeException() {
            assertThatThrownBy(() -> statisticsService.getOfferSalesStatistics(offerId, action, fromDate, null))
                    .isInstanceOf(InvalidDateRangeException.class)
                    .hasMessageContaining("Date range cannot be null");
        }

        @Test
        @DisplayName("throw exception when both dates are null")
        void testGetOfferSalesStatistics_WithBothDatesNull_ThrowsInvalidDateRangeException() {
            assertThatThrownBy(() -> statisticsService.getOfferSalesStatistics(offerId, action, null, null))
                    .isInstanceOf(InvalidDateRangeException.class)
                    .hasMessageContaining("Date range cannot be null");
        }

        @Test
        @DisplayName("throw exception when fromDate is after toDate")
        void testGetOfferSalesStatistics_WithFromDateAfterToDate_ThrowsInvalidDateRangeException() {
            LocalDate invalidFromDate = LocalDate.of(2025, 12, 31);
            LocalDate invalidToDate = LocalDate.of(2025, 1, 1);

            assertThatThrownBy(
                    () -> statisticsService.getOfferSalesStatistics(offerId, action, invalidFromDate, invalidToDate))
                    .isInstanceOf(InvalidDateRangeException.class)
                    .hasMessageContaining("Start date cannot be after end date");
        }
    }


}
