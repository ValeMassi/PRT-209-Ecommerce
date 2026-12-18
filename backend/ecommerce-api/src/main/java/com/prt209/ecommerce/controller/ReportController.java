
package com.prt209.ecommerce.controller;

import com.prt209.ecommerce.dto.ActiveProductReportResponse;
import com.prt209.ecommerce.dto.TopCustomerReportResponse;
import com.prt209.ecommerce.dto.TopSellingProductReportResponse;
import com.prt209.ecommerce.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasRole('ADMIN')")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/active-products")
    public ResponseEntity<List<ActiveProductReportResponse>> getActiveProducts() {
        return ResponseEntity.ok(reportService.getActiveProducts());
    }

    @GetMapping("/top-selling-products")
    public ResponseEntity<List<TopSellingProductReportResponse>> getTopSellingProducts() {
        return ResponseEntity.ok(reportService.getTopSellingProducts());
    }

    @GetMapping("/top-customers")
    public ResponseEntity<List<TopCustomerReportResponse>> getTopCustomers() {
        return ResponseEntity.ok(reportService.getTopCustomers());
    }
}
