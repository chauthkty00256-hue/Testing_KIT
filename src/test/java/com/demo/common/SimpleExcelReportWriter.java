package com.demo.common;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Pure-JDK OOXML (.xlsx) report generator with 2 sheets (Summary & Results).
 * Requires no external Apache POI dependency.
 */
public final class SimpleExcelReportWriter {

    public record TestRecord(
            String testClass,
            String testName,
            String groups,
            String status,
            long durationMs,
            String message
    ) {}

    private SimpleExcelReportWriter() {
    }

    public static void writeReport(Path outputPath, String suiteName, List<TestRecord> records) throws IOException {
        if (outputPath.getParent() != null) {
            Files.createDirectories(outputPath.getParent());
        }

        long passed = records.stream().filter(r -> "PASS".equals(r.status())).count();
        long failed = records.stream().filter(r -> "FAIL".equals(r.status())).count();
        long skipped = records.stream().filter(r -> "SKIP".equals(r.status())).count();
        long total = records.size();
        String generatedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(outputPath))) {
            writeEntry(zos, "[Content_Types].xml", contentTypesXml());
            writeEntry(zos, "_rels/.rels", rootRelsXml());
            writeEntry(zos, "xl/workbook.xml", workbookXml());
            writeEntry(zos, "xl/_rels/workbook.xml.rels", workbookRelsXml());
            writeEntry(zos, "xl/styles.xml", stylesXml());
            writeEntry(zos, "xl/worksheets/sheet1.xml", summarySheetXml(suiteName, generatedAt, total, passed, failed, skipped));
            writeEntry(zos, "xl/worksheets/sheet2.xml", resultsSheetXml(records));
        }
    }

    private static void writeEntry(ZipOutputStream zos, String name, String content) throws IOException {
        zos.putNextEntry(new ZipEntry(name));
        OutputStreamWriter writer = new OutputStreamWriter(zos, StandardCharsets.UTF_8);
        writer.write(content);
        writer.flush();
        zos.closeEntry();
    }

    private static String summarySheetXml(String suiteName, String generatedAt, long total, long passed, long failed, long skipped) {
        double passRate = total == 0 ? 0.0 : (passed * 100.0 / total);
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        sb.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>");
        appendRow(sb, 1, new String[]{"Metric", "Value"}, true);
        appendRow(sb, 2, new String[]{"Suite Name", suiteName}, false);
        appendRow(sb, 3, new String[]{"Generated At", generatedAt}, false);
        appendRow(sb, 4, new String[]{"Total Executed", String.valueOf(total)}, false);
        appendRow(sb, 5, new String[]{"Passed", String.valueOf(passed)}, false);
        appendRow(sb, 6, new String[]{"Failed", String.valueOf(failed)}, false);
        appendRow(sb, 7, new String[]{"Skipped", String.valueOf(skipped)}, false);
        appendRow(sb, 8, new String[]{"Pass Rate (%)", String.format("%.2f%%", passRate)}, false);
        sb.append("</sheetData></worksheet>");
        return sb.toString();
    }

    private static String resultsSheetXml(List<TestRecord> records) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        sb.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>");
        appendRow(sb, 1, new String[]{"#", "Class", "Test Case", "Groups", "Status", "Duration (ms)", "Message / Error"}, true);
        int rowIdx = 2;
        for (int i = 0; i < records.size(); i++) {
            TestRecord r = records.get(i);
            appendRow(sb, rowIdx++, new String[]{
                    String.valueOf(i + 1),
                    safe(r.testClass()),
                    safe(r.testName()),
                    safe(r.groups()),
                    safe(r.status()),
                    String.valueOf(r.durationMs()),
                    safe(r.message())
            }, false);
        }
        sb.append("</sheetData></worksheet>");
        return sb.toString();
    }

    private static void appendRow(StringBuilder sb, int rowNumber, String[] cells, boolean header) {
        sb.append("<row r=\"").append(rowNumber).append("\">");
        for (int col = 0; col < cells.length; col++) {
            String cellRef = columnName(col) + rowNumber;
            String styleAttr = header ? " s=\"1\"" : "";
            sb.append("<c r=\"").append(cellRef).append("\" t=\"inlineStr\"").append(styleAttr).append(">")
                    .append("<is><t>").append(escapeXml(cells[col])).append("</t></is></c>");
        }
        sb.append("</row>");
    }

    private static String columnName(int index) {
        StringBuilder col = new StringBuilder();
        int n = index;
        while (n >= 0) {
            col.insert(0, (char) ('A' + (n % 26)));
            n = (n / 26) - 1;
        }
        return col.toString();
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String escapeXml(String input) {
        if (input == null) {
            return "";
        }
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;")
                .replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]", " ");
    }

    private static String contentTypesXml() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
                + "<Override PartName=\"/xl/worksheets/sheet2.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
                + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
                + "</Types>";
    }

    private static String rootRelsXml() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                + "</Relationships>";
    }

    private static String workbookXml() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
                + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                + "<sheets>"
                + "<sheet name=\"Summary\" sheetId=\"1\" r:id=\"rId1\"/>"
                + "<sheet name=\"Test Results\" sheetId=\"2\" r:id=\"rId2\"/>"
                + "</sheets></workbook>";
    }

    private static String workbookRelsXml() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
                + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet2.xml\"/>"
                + "<Relationship Id=\"rId3\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>"
                + "</Relationships>";
    }

    private static String stylesXml() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                + "<fonts count=\"2\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"11\"/><name val=\"Calibri\"/></font></fonts>"
                + "<fills count=\"2\"><fill><patternFill patternType=\"none\"/></fill>"
                + "<fill><patternFill patternType=\"gray125\"/></fill></fills>"
                + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
                + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
                + "<cellXfs count=\"2\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
                + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"/></cellXfs>"
                + "</styleSheet>";
    }
}
