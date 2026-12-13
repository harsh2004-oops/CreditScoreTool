package com.creditscore.report.controller;

import com.creditscore.common.exception.ReportGenerationException;
import com.creditscore.common.security.AccessGuard;
import com.creditscore.common.security.AuthUser;
import com.creditscore.report.dto.ReportDTO;
import com.creditscore.report.entity.Report;
import com.creditscore.report.service.ReportService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/reports")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) { this.service = service; }

    /** Starts report generation. Returns 202 immediately; poll GET /reports/{id} for the status. */
    @PostMapping
    public ResponseEntity<ReportDTO> request(@RequestParam Long userId,
                                             @RequestParam(defaultValue = "PDF") String format,
                                             @RequestHeader("Authorization") String authorization) {
        AccessGuard.requireSelfOrOfficer(userId);
        return ResponseEntity.accepted().body(service.request(userId, format, authorization));
    }

    @GetMapping
    public List<ReportDTO> list(@RequestParam Long userId) {
        AccessGuard.requireSelfOrOfficer(userId);
        return service.list(userId);
    }

    @GetMapping("/{id}")
    public ReportDTO status(@PathVariable Long id) {
        Report report = load(id);
        return new ReportDTO(report);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        Report report = load(id);
        if (!Report.COMPLETED.equals(report.getStatus())) {
            throw new ReportGenerationException("Report is not ready (status " + report.getStatus() + ")");
        }
        boolean pdf = "PDF".equals(report.getFormat());
        return ResponseEntity.ok()
                .contentType(pdf ? MediaType.APPLICATION_PDF : MediaType.TEXT_HTML)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"credit-report-" + id + (pdf ? ".pdf" : ".html") + "\"")
                .body(report.getContent());
    }

    private Report load(Long id) {
        Report report;
        try {
            report = service.find(id);
        } catch (NoSuchElementException e) {
            throw new com.creditscore.common.exception.CreditScoreNotFoundException(e.getMessage());
        }
        AuthUser caller = AccessGuard.current();
        service.assertOwnerOrOfficer(report, caller.getUserId(), caller.isOfficer());
        return report;
    }
}
