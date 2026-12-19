package com.finance.tracker;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

public final class ReportExportService {

    private ReportExportService() {
        // Utility class: callers use the static export methods.
    }

    // ==========================================
    // EXPORT REPORT TO CSV
    // ==========================================

    public static void exportCsv(
            Path file,
            FinanceManager financeManager,
            YearMonth month) throws IOException {

        ArrayList<Transaction> transactions =
                financeManager.getTransactionsForMonth(month);

        transactions.sort(
                Comparator.comparing(Transaction::getDate).reversed()
        );

        try (BufferedWriter writer = Files.newBufferedWriter(
                file,
                StandardCharsets.UTF_8)) {

            // UTF-8 BOM helps Microsoft Excel recognise the encoding.
            writer.write('\uFEFF');

            writeCsvRow(writer, "Personal Finance Tracker");
            writeCsvRow(writer, "Monthly Financial Report");
            writeCsvRow(
                    writer,
                    "Report month",
                    month.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
            );
            writeCsvRow(writer, "Generated on", LocalDate.now().toString());

            writer.newLine();

            writeCsvRow(writer, "Financial Summary");
            writeCsvRow(
                    writer,
                    "Total income (GBP)",
                    financeManager.getMonthlyIncome(month)
                            .setScale(2, RoundingMode.HALF_UP)
                            .toPlainString()
            );
            writeCsvRow(
                    writer,
                    "Total expenses (GBP)",
                    financeManager.getMonthlyExpenses(month)
                            .setScale(2, RoundingMode.HALF_UP)
                            .toPlainString()
            );
            writeCsvRow(
                    writer,
                    "Net balance (GBP)",
                    financeManager.getMonthlyBalance(month)
                            .setScale(2, RoundingMode.HALF_UP)
                            .toPlainString()
            );
            writeCsvRow(
                    writer,
                    "Transaction count",
                    String.valueOf(transactions.size())
            );

            writer.newLine();

            writeCsvRow(
                    writer,
                    "Date",
                    "Description",
                    "Category",
                    "Type",
                    "Amount (GBP)"
            );

            DateTimeFormatter dateFormatter =
                    DateTimeFormatter.ISO_LOCAL_DATE;

            for (Transaction transaction : transactions) {
                writeCsvRow(
                        writer,
                        transaction.getDate().format(dateFormatter),
                        safeSpreadsheetText(transaction.getDescription()),
                        safeSpreadsheetText(transaction.getCategory()),
                        transaction.getType(),
                        transaction.getAmount()
                                .setScale(2, RoundingMode.HALF_UP)
                                .toPlainString()
                );
            }
        }
    }

    private static void writeCsvRow(
            BufferedWriter writer,
            String... values) throws IOException {

        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                writer.write(',');
            }

            String value = values[i] == null ? "" : values[i];
            writer.write('"');
            writer.write(value.replace("\"", "\"\""));
            writer.write('"');
        }

        writer.newLine();
    }

    // Protect spreadsheet users from formula-like text in descriptions/categories.
    private static String safeSpreadsheetText(String value) {
        if (value == null) {
            return "";
        }

        String trimmed = value.stripLeading();
        if (!trimmed.isEmpty() && "=+-@".indexOf(trimmed.charAt(0)) >= 0) {
            return "'" + value;
        }

        return value;
    }

    // ==========================================
    // EXPORT REPORT TO PDF
    // ==========================================

    public static void exportPdf(
            Path file,
            FinanceManager financeManager,
            YearMonth month) throws IOException {

        ArrayList<Transaction> transactions =
                financeManager.getTransactionsForMonth(month);

        transactions.sort(
                Comparator.comparing(Transaction::getDate).reversed()
        );

        try (PDDocument document = new PDDocument()) {
            PdfReportWriter writer = new PdfReportWriter(document);

            try {
                writer.writeLine("PERSONAL FINANCE TRACKER", true, 20);
                writer.writeLine("Monthly Financial Report", true, 14);
                writer.writeLine(
                        "Report month: "
                                + month.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                        false,
                        11
                );
                writer.writeLine("Generated: " + LocalDate.now(), false, 9);
                writer.writeLine("", false, 8);

                writer.writeLine("FINANCIAL SUMMARY", true, 13);
                writer.writeLine(
                        "Total income: "
                                + formatCurrency(financeManager.getMonthlyIncome(month)),
                        false,
                        11
                );
                writer.writeLine(
                        "Total expenses: "
                                + formatCurrency(financeManager.getMonthlyExpenses(month)),
                        false,
                        11
                );
                writer.writeLine(
                        "Net balance: "
                                + formatCurrency(financeManager.getMonthlyBalance(month)),
                        true,
                        11
                );
                writer.writeLine(
                        "Transaction count: " + transactions.size(),
                        false,
                        11
                );
                writer.writeLine("", false, 8);

                writer.writeLine("SPENDING BY CATEGORY", true, 13);

                Map<String, BigDecimal> categoryTotals =
                        new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

                for (Transaction transaction : transactions) {
                    if ("Expense".equals(transaction.getType())) {
                        categoryTotals.merge(
                                transaction.getCategory(),
                                transaction.getAmount(),
                                BigDecimal::add
                        );
                    }
                }

                if (categoryTotals.isEmpty()) {
                    writer.writeLine(
                            "No expenses recorded for this month.",
                            false,
                            10
                    );
                } else {
                    List<Map.Entry<String, BigDecimal>> categories =
                            new ArrayList<>(categoryTotals.entrySet());

                    categories.sort(
                            Map.Entry.<String, BigDecimal>comparingByValue()
                                    .reversed()
                    );

                    for (Map.Entry<String, BigDecimal> category : categories) {
                        writer.writeLine(
                                category.getKey() + ": "
                                        + formatCurrency(category.getValue()),
                                false,
                                10
                        );
                    }
                }

                writer.writeLine("", false, 8);
                writer.writeLine("TRANSACTION DETAILS", true, 13);
                writer.writeLine(
                        "Date | Type | Category | Amount | Description",
                        true,
                        9
                );

                DateTimeFormatter dateFormatter =
                        DateTimeFormatter.ofPattern("dd MMM yyyy");

                for (Transaction transaction : transactions) {
                    String sign = "Income".equals(transaction.getType()) ? "+" : "-";

                    String line = transaction.getDate().format(dateFormatter)
                            + " | " + transaction.getType()
                            + " | " + transaction.getCategory()
                            + " | " + sign + formatCurrency(transaction.getAmount())
                            + " | " + transaction.getDescription();

                    writer.writeLine(line, false, 9);
                }

                writer.finish();
                document.save(file.toFile());
            } finally {
                writer.close();
            }
        }
    }

    private static String formatCurrency(BigDecimal amount) {
        return java.text.NumberFormat
                .getCurrencyInstance(Locale.UK)
                .format(amount);
    }

    // ==========================================
    // PDF PAGE WRITER
    // ==========================================

    private static class PdfReportWriter {

        private static final float LEFT_MARGIN = 50;
        private static final float TOP_MARGIN = 55;
        private static final float BOTTOM_MARGIN = 55;
        private static final int MAX_LINE_LENGTH = 95;

        private final PDDocument document;
        private final PDType1Font regularFont;
        private final PDType1Font boldFont;

        private PDPageContentStream contentStream;
        private float currentY;

        private PdfReportWriter(PDDocument document) throws IOException {
            this.document = document;

            regularFont = new PDType1Font(
                    Standard14Fonts.FontName.HELVETICA
            );
            boldFont = new PDType1Font(
                    Standard14Fonts.FontName.HELVETICA_BOLD
            );

            startNewPage();
        }

        private void writeLine(
                String text,
                boolean bold,
                float fontSize) throws IOException {

            String safeText = safePdfText(text);
            List<String> lines = wrapText(safeText, MAX_LINE_LENGTH);
            PDType1Font font = bold ? boldFont : regularFont;

            for (String line : lines) {
                if (currentY < BOTTOM_MARGIN) {
                    startNewPage();
                }

                if (!line.isEmpty()) {
                    contentStream.beginText();
                    contentStream.setFont(font, fontSize);
                    contentStream.newLineAtOffset(LEFT_MARGIN, currentY);
                    contentStream.showText(line);
                    contentStream.endText();
                }

                currentY -= fontSize + 6;
            }
        }

        private void startNewPage() throws IOException {
            if (contentStream != null) {
                contentStream.close();
            }

            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            contentStream = new PDPageContentStream(document, page);
            currentY = page.getMediaBox().getHeight() - TOP_MARGIN;
        }

        private void finish() throws IOException {
            if (contentStream != null) {
                contentStream.close();
                contentStream = null;
            }
        }

        private void close() throws IOException {
            finish();
        }

        // Standard PDF fonts support a limited character set.
        private String safePdfText(String text) {
            StringBuilder result = new StringBuilder();

            for (int i = 0; i < text.length(); i++) {
                char character = text.charAt(i);

                if (character == '\n' || character == '\r' || character == '\t') {
                    result.append(' ');
                } else if (character >= 32 && character <= 255) {
                    result.append(character);
                } else if (character == '\u2018' || character == '\u2019') {
                    result.append('\'');
                } else if (character == '\u2013' || character == '\u2014') {
                    result.append('-');
                } else {
                    result.append('?');
                }
            }

            return result.toString();
        }

        private List<String> wrapText(String text, int maximumLength) {
            List<String> lines = new ArrayList<>();

            if (text.isEmpty()) {
                lines.add("");
                return lines;
            }

            String remaining = text;

            while (remaining.length() > maximumLength) {
                int breakPosition = remaining.lastIndexOf(' ', maximumLength);

                if (breakPosition <= 0) {
                    breakPosition = maximumLength;
                }

                lines.add(remaining.substring(0, breakPosition));
                remaining = remaining.substring(breakPosition).stripLeading();
            }

            lines.add(remaining);
            return lines;
        }
    }
}
