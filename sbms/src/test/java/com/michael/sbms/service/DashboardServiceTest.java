package com.michael.sbms.service;

import com.michael.sbms.repository.CustomerRepository;
import com.michael.sbms.repository.JobOrderRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class DashboardServiceTest {

    private final CustomerRepository customerRepository = mock(CustomerRepository.class);
    private final JobOrderRepository jobOrderRepository = mock(JobOrderRepository.class);
    private final DashboardService dashboardService =
            new DashboardService(customerRepository, jobOrderRepository);

    @Test
    void todaySalesUsesDatabaseAggregate() {
        when(jobOrderRepository.sumAmountByDate(LocalDate.now())).thenReturn(1250.0);

        assertEquals("₱1,250.00", dashboardService.getTodaySales());
        verify(jobOrderRepository).sumAmountByDate(LocalDate.now());
        verify(jobOrderRepository, never()).findByDate(any());
    }

    @Test
    void monthlySalesUsesCurrentMonthRange() {
        YearMonth month = YearMonth.now();
        when(jobOrderRepository.sumAmountBetweenDates(month.atDay(1), month.atEndOfMonth()))
                .thenReturn(5000.0);

        assertEquals("₱5,000.00", dashboardService.getMonthlySales());
        verify(jobOrderRepository).sumAmountBetweenDates(month.atDay(1), month.atEndOfMonth());
    }

    @Test
    void totalSalesUsesDatabaseAggregate() {
        when(jobOrderRepository.sumAllAmounts()).thenReturn(9000.0);

        assertEquals("₱9,000.00", dashboardService.getTotalSales());
        verify(jobOrderRepository).sumAllAmounts();
    }
}
