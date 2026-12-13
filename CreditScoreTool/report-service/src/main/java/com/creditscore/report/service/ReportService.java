package com.creditscore.report.service;

import com.creditscore.common.exception.UnauthorizedAccessException;
import com.creditscore.report.dto.ReportDTO;
import com.creditscore.report.entity.Report;
import com.creditscore.report.repository.ReportRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final ReportRepository repository;
    private final ReportGenerator generator;

    public ReportService(ReportRepository repository, ReportGenerator generator) {
        this.repository = repository;
        this.generator = generator;
    }

    /** Saves a PENDING report (committed immediately) and hands generation to the async worker. */
    public ReportDTO request(Long userId, String format, String authorizationHeader) {
        String normalised = "HTML".equalsIgnoreCase(format) ? "HTML" : "PDF";
        Report report = new Report();
        report.setUserId(userId);
        report.setFormat(normalised);
        report = repository.save(report);
        generator.generate(report.getId(), authorizationHeader);
        return new ReportDTO(report);
    }

    public List<ReportDTO> list(Long userId) {
        return repository.findTop20ByUserIdOrderByCreatedAtDescIdDesc(userId).stream().map(ReportDTO::new).collect(Collectors.toList());
    }

    public Report find(Long reportId) {
        return repository.findById(reportId).orElseThrow(() -> new NoSuchElementException("Report " + reportId + " not found"));
    }

    public void assertOwnerOrOfficer(Report report, Long callerId, boolean officer) {
        if (!officer && !report.getUserId().equals(callerId)) {
            throw new UnauthorizedAccessException("You can only access your own reports");
        }
    }
}
