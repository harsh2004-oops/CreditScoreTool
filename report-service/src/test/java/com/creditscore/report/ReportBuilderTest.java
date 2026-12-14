package com.creditscore.report;

import com.creditscore.common.dto.ScoreDTO;
import com.creditscore.report.service.ReportBuilder;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReportBuilderTest {

    private final ReportBuilder builder = new ReportBuilder();

    private List<ScoreDTO> history() {
        return Arrays.asList(
                new ScoreDTO(1L, 5L, 640, "FAIR", 0, LocalDateTime.of(2026, 1, 10, 9, 0)),
                new ScoreDTO(2L, 5L, 702, "GOOD", 62, LocalDateTime.of(2026, 2, 10, 9, 0)));
    }

    @Test
    void htmlContainsLatestScoreAndRows() {
        String html = new String(builder.html(5L, history()), StandardCharsets.UTF_8);
        assertTrue(html.contains("702"));
        assertTrue(html.contains("GOOD"));
        assertTrue(html.contains("640"));
    }

    @Test
    void htmlHandlesEmptyHistory() {
        String html = new String(builder.html(5L, Collections.<ScoreDTO>emptyList()), StandardCharsets.UTF_8);
        assertTrue(html.contains("No credit score"));
    }

    @Test
    void pdfStartsWithPdfMagicBytes() {
        byte[] pdf = builder.pdf(5L, history());
        assertTrue(pdf.length > 200);
        assertEquals("%PDF", new String(pdf, 0, 4, StandardCharsets.US_ASCII));
    }
}
