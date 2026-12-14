package com.michael.sbms.controller.api;

import com.michael.sbms.service.DashboardService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardApiController {
    private final DashboardService service;
    public DashboardApiController(DashboardService service) { this.service = service; }

    @GetMapping
    public Map<String, Object> get() {
        return Map.of("totalCustomers", service.getTotalCustomers(),
                "totalJobOrders", service.getTotalJobOrders(),
                "todaySales", service.getTodaySales(),
                "monthlySales", service.getMonthlySales(),
                "totalSales", service.getTotalSales());
    }
}
