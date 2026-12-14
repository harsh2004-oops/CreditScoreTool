package com.creditscore.report.service;

import com.creditscore.common.dto.ScoreDTO;
import com.creditscore.common.exception.ReportGenerationException;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Renders a credit report as PDF (OpenPDF) or HTML. */
@Component
public class ReportBuilder {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public byte[] html(Long userId, List<ScoreDTO> history) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><title>Credit Report</title>")
          .append("<style>body{font-family:Arial,sans-serif;margin:40px;color:#222}table{border-collapse:collapse;width:100%}")
          .append("th,td{border:1px solid #ccc;padding:8px;text-align:left}th{background:#f0f4f8}.big{font-size:40px;font-weight:bold}</style>")
          .append("</head><body><h1>Credit Score Report</h1><p>Customer ID: ").append(userId).append("</p>");
        if (history.isEmpty()) {
            sb.append("<p>No credit score has been calculated yet.</p>");
        } else {
            ScoreDTO latest = history.get(history.size() - 1);
            sb.append("<p class=\"big\">").append(latest.getScore()).append("</p><p>Rating: <b>")
              .append(latest.getRating()).append("</b></p><h2>Score history</h2><table><tr><th>Date</th><th>Score</th><th>Rating</th><th>Change</th></tr>");
            for (ScoreDTO s : history) {
                sb.append("<tr><td>").append(s.getCalculatedAt().format(FMT)).append("</td><td>").append(s.getScore())
                  .append("</td><td>").append(s.getRating()).append("</td><td>").append(s.getChangeFromPrevious()).append("</td></tr>");
            }
            sb.append("</table>");
        }
        sb.append("</body></html>");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] pdf(Long userId, List<ScoreDTO> history) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document doc = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter.getInstance(doc, out);
            doc.open();
            doc.add(new Paragraph("Credit Score Report", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20)));
            doc.add(new Paragraph("Customer ID: " + userId, FontFactory.getFont(FontFactory.HELVETICA, 11)));
            doc.add(new Paragraph(" "));
            if (history.isEmpty()) {
                doc.add(new Paragraph("No credit score has been calculated yet."));
            } else {
                ScoreDTO latest = history.get(history.size() - 1);
                doc.add(new Paragraph("Current score: " + latest.getScore(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 28)));
                doc.add(new Paragraph("Rating: " + latest.getRating(), FontFactory.getFont(FontFactory.HELVETICA, 13)));
                doc.add(new Paragraph(" "));
                doc.add(new Paragraph("Score history", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
                doc.add(new Paragraph(" "));
                PdfPTable table = new PdfPTable(4);
                table.setWidthPercentage(100);
                for (String h : new String[]{"Date", "Score", "Rating", "Change"}) {
                    PdfPCell cell = new PdfPCell(new Paragraph(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
                    cell.setHorizontalAlignment(Element.ALIGN_LEFT);
                    cell.setPadding(5);
                    table.addCell(cell);
                }
                Font body = FontFactory.getFont(FontFactory.HELVETICA, 10);
                for (ScoreDTO s : history) {
                    table.addCell(new Paragraph(s.getCalculatedAt().format(FMT), body));
                    table.addCell(new Paragraph(String.valueOf(s.getScore()), body));
                    table.addCell(new Paragraph(s.getRating(), body));
                    table.addCell(new Paragraph(String.valueOf(s.getChangeFromPrevious()), body));
                }
                doc.add(table);
            }
            doc.close();
            return out.toByteArray();
        } catch (DocumentException e) {
            throw new ReportGenerationException("Could not render PDF", e);
        }
    }
}
