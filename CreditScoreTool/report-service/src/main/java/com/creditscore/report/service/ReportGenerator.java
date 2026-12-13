package com.creditscore.report.service;

import com.creditscore.common.dto.ScoreDTO;
import com.creditscore.report.entity.Report;
import com.creditscore.report.repository.ReportRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/** Builds reports in the background so HTTP requests return immediately. */
@Service
public class ReportGenerator {

    private static final Logger log = LogManager.getLogger(ReportGenerator.class);

    private final ReportRepository repository;
    private final ScoringClient scoringClient;
    private final ReportBuilder builder;

    public ReportGenerator(ReportRepository repository, ScoringClient scoringClient, ReportBuilder builder) {
        this.repository = repository;
        this.scoringClient = scoringClient;
        this.builder = builder;
    }

    @Async("reportExecutor")
    public void generate(Long reportId, String authorizationHeader) {
        Report report = repository.findById(reportId).orElse(null);
        if (report == null) return;
        try {
            List<ScoreDTO> history = scoringClient.fetchHistory(report.getUserId(), authorizationHeader);
            report.setContent("PDF".equals(report.getFormat())
                    ? builder.pdf(report.getUserId(), history)
                    : builder.html(report.getUserId(), history));
            report.setStatus(Report.COMPLETED);
        } catch (Exception e) {
            log.error("Report {} failed", reportId, e);
            report.setStatus(Report.FAILED);
            String msg = String.valueOf(e.getMessage());
            report.setErrorMessage(msg.length() > 290 ? msg.substring(0, 290) : msg);
        }
        report.setCompletedAt(LocalDateTime.now());
        repository.save(report);
    }
}
