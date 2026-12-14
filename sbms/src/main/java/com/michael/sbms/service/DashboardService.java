package com.michael.sbms.service;

import com.michael.sbms.repository.CustomerRepository;
import com.michael.sbms.repository.JobOrderRepository;
import com.michael.sbms.util.FormatUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final CustomerRepository customerRepository;
    private final JobOrderRepository jobOrderRepository;

    public DashboardService(
            CustomerRepository customerRepository,
            JobOrderRepository jobOrderRepository) {
        this.customerRepository = customerRepository;
        this.jobOrderRepository = jobOrderRepository;
    }

    public long getTotalCustomers() {
        return customerRepository.count();
    }

    public long getTotalJobOrders() {
        return jobOrderRepository.count();
    }

    public String getTodaySales() {
        double amount = jobOrderRepository.sumAmountByDate(LocalDate.now());
        return formatAmount(amount);
    }

    public String getMonthlySales() {
        YearMonth currentMonth = YearMonth.now();
        double amount = jobOrderRepository.sumAmountBetweenDates(
                currentMonth.atDay(1),
                currentMonth.atEndOfMonth());

        return formatAmount(amount);
    }

    public String getTotalSales() {
        return formatAmount(jobOrderRepository.sumAllAmounts());
    }

    private String formatAmount(Double amount) {
        return FormatUtil.formatMoney(BigDecimal.valueOf(amount == null ? 0.0 : amount));
    }
}
