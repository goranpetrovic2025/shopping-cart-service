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
        offerId = "offer123";
        action = ActionType.ADD;
        fromDate = LocalDate.of(2025, 1, 1);
        toDate = LocalDate.of(2025, 12, 31);
    }

    // ==================== HAPPY PATH TESTS ====================

    @Nested
    @DisplayName("getOfferSalesStatistics() - Happy Path Tests")
    class HappyPathTests {

        @Test
        @DisplayName("Should return count when statistics exist")
        void testGetOfferSalesStatistics_WithValidDateRange_ReturnsCount() {
            // Given
            Long expectedCount = 42L;
            when(cartRepository.countSoldItemsByOfferAndAction(
                    eq(offerId),
                    eq(action),
                    any(LocalDateTime.class),
                    any(LocalDateTime.class)))
                    .thenReturn(expectedCount);

            // When
            Long result = statisticsService.getOfferSalesStatistics(offerId, action, fromDate, toDate);

            // Then
            assertThat(result).isEqualTo(expectedCount);
            verify(cartRepository).countSoldItemsByOfferAndAction(
                    eq(offerId),
                    eq(action),
                    any(LocalDateTime.class),
                    any(LocalDateTime.class));
        }

        @Test
        @DisplayName("Should return zero when no results found")
        void testGetOfferSalesStatistics_WithNoResults_ReturnsZero() {
            // Given
            when(cartRepository.countSoldItemsByOfferAndAction(
                    eq(offerId),
                    eq(action),
                    any(LocalDateTime.class),
                    any(LocalDateTime.class)))
                    .thenReturn(0L);

            // When
            Long result = statisticsService.getOfferSalesStatistics(offerId, action, fromDate, toDate);

            // Then
            assertThat(result).isZero();
        }

        @Test
        @DisplayName("Should handle same from and to date")
        void testGetOfferSalesStatistics_WithSameFromAndToDate_ReturnsCountForSingleDay() {
            // Given
            LocalDate singleDate = LocalDate.of(2025, 6, 15);
            Long expectedCount = 5L;

            when(cartRepository.countSoldItemsByOfferAndAction(
                    eq(offerId),
                    eq(action),
                    any(LocalDateTime.class),
                    any(LocalDateTime.class)))
                    .thenReturn(expectedCount);

            // When
            Long result = statisticsService.getOfferSalesStatistics(offerId, action, singleDate, singleDate);

            // Then
            assertThat(result).isEqualTo(expectedCount);
        }

        @Test
        @DisplayName("Should return different counts for different action types")
        void testGetOfferSalesStatistics_WithDifferentActionTypes_ReturnsDifferentCounts() {
            // Given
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

            // When
            Long addResult = statisticsService.getOfferSalesStatistics(offerId, ActionType.ADD, fromDate, toDate);
            Long modifyResult = statisticsService.getOfferSalesStatistics(offerId, ActionType.MODIFY, fromDate, toDate);

            // Then
            assertThat(addResult).isEqualTo(addCount);
            assertThat(modifyResult).isEqualTo(modifyCount);
            assertThat(addResult).isNotEqualTo(modifyResult);
        }
    }

    // ==================== ERROR PATH TESTS ====================

    @Nested
    @DisplayName("getOfferSalesStatistics() - Error Path Tests")
    class ErrorPathTests {

        @Test
        @DisplayName("Should throw exception when fromDate is null")
        void testGetOfferSalesStatistics_WithNullFromDate_ThrowsInvalidDateRangeException() {
            // When & Then
            assertThatThrownBy(() -> statisticsService.getOfferSalesStatistics(offerId, action, null, toDate))
                    .isInstanceOf(InvalidDateRangeException.class)
                    .hasMessageContaining("Date range cannot be null");
        }

        @Test
        @DisplayName("Should throw exception when toDate is null")
        void testGetOfferSalesStatistics_WithNullToDate_ThrowsInvalidDateRangeException() {
            // When & Then
            assertThatThrownBy(() -> statisticsService.getOfferSalesStatistics(offerId, action, fromDate, null))
                    .isInstanceOf(InvalidDateRangeException.class)
                    .hasMessageContaining("Date range cannot be null");
        }

        @Test
        @DisplayName("Should throw exception when both dates are null")
        void testGetOfferSalesStatistics_WithBothDatesNull_ThrowsInvalidDateRangeException() {
            // When & Then
            assertThatThrownBy(() -> statisticsService.getOfferSalesStatistics(offerId, action, null, null))
                    .isInstanceOf(InvalidDateRangeException.class)
                    .hasMessageContaining("Date range cannot be null");
        }

        @Test
        @DisplayName("Should throw exception when fromDate is after toDate")
        void testGetOfferSalesStatistics_WithFromDateAfterToDate_ThrowsInvalidDateRangeException() {
            // Given
            LocalDate invalidFromDate = LocalDate.of(2025, 12, 31);
            LocalDate invalidToDate = LocalDate.of(2025, 1, 1);

            // When & Then
            assertThatThrownBy(
                    () -> statisticsService.getOfferSalesStatistics(offerId, action, invalidFromDate, invalidToDate))
                    .isInstanceOf(InvalidDateRangeException.class)
                    .hasMessageContaining("Start date cannot be after end date");
        }
    }

    // ==================== EDGE CASE TESTS ====================

    @Nested
    @DisplayName("getOfferSalesStatistics() - Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should handle very large date range")
        void testGetOfferSalesStatistics_WithVeryLargeDateRange_ReturnsCount() {
            // Given
            LocalDate veryOldDate = LocalDate.of(2000, 1, 1);
            LocalDate futureDate = LocalDate.of(2099, 12, 31);
            Long expectedCount = 1000L;

            when(cartRepository.countSoldItemsByOfferAndAction(
                    eq(offerId),
                    eq(action),
                    any(LocalDateTime.class),
                    any(LocalDateTime.class)))
                    .thenReturn(expectedCount);

            // When
            Long result = statisticsService.getOfferSalesStatistics(offerId, action, veryOldDate, futureDate);

            // Then
            assertThat(result).isEqualTo(expectedCount);
        }

        @Test
        @DisplayName("Should handle DELETE action type")
        void testGetOfferSalesStatistics_WithDeleteAction_ReturnsCount() {
            // Given
            Long expectedCount = 3L;

            when(cartRepository.countSoldItemsByOfferAndAction(
                    eq(offerId),
                    eq(ActionType.DELETE),
                    any(LocalDateTime.class),
                    any(LocalDateTime.class)))
                    .thenReturn(expectedCount);

            // When
            Long result = statisticsService.getOfferSalesStatistics(offerId, ActionType.DELETE, fromDate, toDate);

            // Then
            assertThat(result).isEqualTo(expectedCount);
        }

        @Test
        @DisplayName("Should convert LocalDate to LocalDateTime boundaries correctly")
        void testGetOfferSalesStatistics_ConvertsDateTimeBoundariesCorrectly() {
            // Given
            when(cartRepository.countSoldItemsByOfferAndAction(
                    eq(offerId),
                    eq(action),
                    any(LocalDateTime.class),
                    any(LocalDateTime.class)))
                    .thenReturn(10L);

            // When
            statisticsService.getOfferSalesStatistics(offerId, action, fromDate, toDate);

            // Then
            verify(cartRepository).countSoldItemsByOfferAndAction(
                    eq(offerId),
                    eq(action),
                    eq(fromDate.atStartOfDay()), // Start of day
                    eq(toDate.atTime(23, 59, 59, 999999999))); // End of day
        }
    }
}
