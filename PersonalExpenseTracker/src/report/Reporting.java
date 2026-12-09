package report;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Interface defining reporting capabilities.
 * Demonstrates abstract, default, static, and private interface methods (Module 4).
 */
public interface Reporting {

    void generateSummaryReport();

    String buildReportContent();

    default String formatCurrency(double amount) {
        return String.format("INR %,.2f", amount);
    }

    default String formatReportHeader(String title) {
        String line = repeatChar('=', 72);
        return line + "\n  " + title.toUpperCase() + "\n  Generated: " + getReportTimestamp() + "\n" + line;
    }

    default void printDivider() {
        System.out.println(repeatChar('-', 72));
    }

    static String getReportTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    static double calculatePercentage(double part, double total) {
        if (total <= 0.0) {
            return 0.0;
        }
        return (part / total) * 100.0;
    }

    private String repeatChar(char c, int count) {
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}
