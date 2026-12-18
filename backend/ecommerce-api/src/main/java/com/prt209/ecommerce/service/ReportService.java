
package com.prt209.ecommerce.service;

import com.prt209.ecommerce.dto.ActiveProductReportResponse;
import com.prt209.ecommerce.dto.TopCustomerReportResponse;
import com.prt209.ecommerce.dto.TopSellingProductReportResponse;
import com.prt209.ecommerce.repository.ReportRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ReportService {

    private final ReportRepository reportRepository;

    public ReportService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public List<ActiveProductReportResponse> getActiveProducts() {
        return reportRepository.findActiveProductsReport()
                .stream()
                .map(row -> new ActiveProductReportResponse(
                        ((Number) row[0]).longValue(),
                        (String) row[1],
                        (BigDecimal) row[2],
                        ((Number) row[3]).intValue()
                ))
                .toList();
    }

    public List<TopSellingProductReportResponse> getTopSellingProducts() {
        return reportRepository.findTopSellingProducts()
                .stream()
                .map(row -> new TopSellingProductReportResponse(
                        ((Number) row[0]).longValue(),
                        (String) row[1],
                        ((Number) row[2]).longValue()
                ))
                .toList();
    }

    public List<TopCustomerReportResponse> getTopCustomers() {
        return reportRepository.findTopCustomers()
                .stream()
                .map(row -> new TopCustomerReportResponse(
                        ((Number) row[0]).longValue(),
                        (String) row[1],
                        ((Number) row[2]).longValue()
                ))
                .toList();
    }
}
