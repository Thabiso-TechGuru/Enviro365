package com.enviro.assessment.junior.thabiso.service;

import com.enviro.assessment.junior.thabiso.exception.ResourceNotFoundException;
import com.enviro.assessment.junior.thabiso.model.WithdrawalNotice;
import com.enviro.assessment.junior.thabiso.repository.InvestmentProductRepository;
import com.enviro.assessment.junior.thabiso.repository.WithdrawalNoticeRepository;
import com.opencsv.CSVWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service responsible for generating CSV withdrawal statements.
 *
 * Satisfies the mandatory requirement:
 *   "Export CSV statements with filtering"
 *
 * Supports filtering by:
 *   - productId (optional) - export for a single product only
 *   - startDate / endDate (optional) - export within a date range
 *
 * Uses OpenCSV to safely handle escaping, quoting, and formatting.
 */
@Service
@RequiredArgsConstructor
public class CsvExportService {

    private final WithdrawalNoticeRepository withdrawalNoticeRepository;
    private final InvestmentProductRepository productRepository;

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Generates a CSV file (as a byte array) of withdrawal notices,
     * optionally filtered by product and/or date range.
     *
     * @param productId optional - filter to a specific product
     * @param startDate optional - only include withdrawals on/after this date
     * @param endDate   optional - only include withdrawals on/before this date
     * @return byte array representing the CSV file content
     * @throws ResourceNotFoundException if productId is provided but doesn't exist
     */
    public byte[] generateWithdrawalCsv(Long productId, LocalDateTime startDate, LocalDateTime endDate) {

        List<WithdrawalNotice> notices = fetchFilteredNotices(productId, startDate, endDate);

        return writeNoticesToCsv(notices);
    }

    /**
     * Fetches withdrawal notices based on which filters were provided.
     * Handles four combinations:
     *   1. productId + date range
     *   2. productId only
     *   3. date range only
     *   4. no filters - all withdrawals
     */
    private List<WithdrawalNotice> fetchFilteredNotices(Long productId, LocalDateTime startDate, LocalDateTime endDate) {

        boolean hasProductFilter = productId != null;
        boolean hasDateFilter = startDate != null && endDate != null;

        if (hasProductFilter && !productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Investment product not found with id: " + productId);
        }

        if (hasProductFilter && hasDateFilter) {
            return withdrawalNoticeRepository.findByProductIdAndCreatedAtBetween(productId, startDate, endDate);
        }

        if (hasProductFilter) {
            return withdrawalNoticeRepository.findByProductIdOrderByCreatedAtDesc(productId);
        }

        if (hasDateFilter) {
            return withdrawalNoticeRepository.findByCreatedAtBetween(startDate, endDate);
        }

        return withdrawalNoticeRepository.findAll();
    }

    /**
     * Converts a list of WithdrawalNotice entities into CSV
     * formatted bytes, ready to be returned as a file download.
     */
    private byte[] writeNoticesToCsv(List<WithdrawalNotice> notices) {

        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

        try (PrintWriter printWriter = new PrintWriter(
                new OutputStreamWriter(byteArrayOutputStream, StandardCharsets.UTF_8));
             CSVWriter csvWriter = new CSVWriter(printWriter)) {

            // Header row
            String[] header = {
                    "Withdrawal ID",
                    "Product Name",
                    "Product Type",
                    "Amount",
                    "Status",
                    "Date Submitted",
                    "Note"
            };
            csvWriter.writeNext(header);

            // Data rows
            for (WithdrawalNotice notice : notices) {
                String[] row = {
                        String.valueOf(notice.getId()),
                        notice.getProduct().getProductName(),
                        notice.getProduct().getProductType().name(),
                        notice.getAmount().toPlainString(),
                        notice.getStatus().name(),
                        notice.getCreatedAt().format(DATE_FORMATTER),
                        notice.getNote() != null ? notice.getNote() : ""
                };
                csvWriter.writeNext(row);
            }

        } catch (Exception e) {
            throw new RuntimeException("Error generating CSV file", e);
        }

        return byteArrayOutputStream.toByteArray();
    }
}