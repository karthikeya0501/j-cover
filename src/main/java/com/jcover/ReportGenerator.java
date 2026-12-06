package com.jcover;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * ReportGenerator
 * Writes a simple HTML coverage report, like JaCoCo's report.
 * Green = good coverage, Yellow = medium, Red = low.
 */
public class ReportGenerator {

    public void generateHtml(CoverageData data, String outputPath) throws IOException {
        double percent = data.getCoveragePercentage();

        String color;
        if (percent >= 80) {
            color = "green";
        } else if (percent >= 50) {
            color = "orange";
        } else {
            color = "red";
        }

        String html = "<html><head><title>J-Cover Report</title></head><body>"
                + "<h1>J-Cover Report</h1>"
                + "<h2>" + data.getClassName() + "</h2>"
                + "<p>Total lines: " + data.getTotalLines() + "</p>"
                + "<p>Covered lines: " + data.getCoveredLines() + "</p>"
                + "<p>Missed lines: " + data.getMissedLines() + "</p>"
                + "<p>Coverage: <b style=\"color:" + color + "\">"
                + String.format("%.1f", percent) + "%</b></p>"
                + "</body></html>";

        Files.writeString(Path.of(outputPath), html);
        System.out.println("Report written to: " + outputPath);
    }
}
