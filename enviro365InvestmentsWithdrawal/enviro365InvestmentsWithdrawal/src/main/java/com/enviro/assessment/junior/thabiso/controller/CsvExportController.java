package com.enviro.assessment.junior.thabiso.controller;

import com.enviro.assessment.junior.thabiso.service.CsvExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * REST controller for CSV export functionality.
 *
 * Base path: /api/export
 *
 * Satisfies the mandatory requirement:
 *   "Export CSV statements with filtering"
 */
@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
public class CsvExportController {

    private final CsvExportService csvExportService;

    /**
     * GET /api/export/withdrawals
     *
     * Downloads a CSV file of withdrawal notices.
     * All query parameters are optional - if none are provided,
     * all withdrawal records are exported.
     *
     * Example requests:
     *   /api/export/withdrawals
     *   /api/export/withdrawals?productId=1
     *   /api/export/withdrawals?startDate=2026-01-01T00:00:00&endDate=2026-12-31T23:59:59
     *   /api/export/withdrawals?productId=1&startDate=2026-01-01T00:00:00&endDate=2026-12-31T23:59:59
     *
     * @param productId optional - filter by investment product
     * @param startDate optional - filter from this date (ISO format)
     * @param endDate   optional - filter up to this date (ISO format)
     * @return CSV file as a downloadable attachment
     */
    @GetMapping("/withdrawals")
    public ResponseEntity<byte[]> exportWithdrawals(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        byte[] csvData = csvExportService.generateWithdrawalCsv(productId, startDate, endDate);

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=withdrawal_statement.csv");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvData);
    }
}