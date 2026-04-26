package edu.acc.neonark.project4restart.util;

// ============================================================
// Utility  : TableFormatter.java
// Description: Renders aligned plain-text tables for the CLI so
//              Warden and certification snapshots display cleanly
//              in terminal output.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

import java.util.List;

public final class TableFormatter {
    private TableFormatter() {
    }

    // --------------------------------------------------------
    // OUTPUT: Render headers and rows as an aligned text table
    // --------------------------------------------------------
    public static String render(String[] headers, List<String[]> rows, int maxWidth) {
        int[] widths = new int[headers.length];
        for (int i = 0; i < headers.length; i++) {
            widths[i] = headers[i].length();
        }

        for (String[] row : rows) {
            for (int i = 0; i < headers.length && i < row.length; i++) {
                widths[i] = Math.max(widths[i], safe(row[i]).length());
            }
        }

        StringBuilder builder = new StringBuilder();
        builder.append(renderRow(headers, widths)).append("\n");
        builder.append(renderDivider(widths)).append("\n");
        for (String[] row : rows) {
            builder.append(renderRow(row, widths)).append("\n");
        }
        return builder.toString();
    }

    // --------------------------------------------------------
    // PRIVATE HELPERS: Build table rows, separators, and values
    // --------------------------------------------------------
    private static String renderRow(String[] values, int[] widths) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < widths.length; i++) {
            if (i > 0) {
                builder.append(" | ");
            }
            builder.append(padRight(safe(i < values.length ? values[i] : ""), widths[i]));
        }
        return builder.toString();
    }

    private static String renderDivider(int[] widths) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < widths.length; i++) {
            if (i > 0) {
                builder.append("-+-");
            }
            for (int j = 0; j < widths[i]; j++) {
                builder.append("-");
            }
        }
        return builder.toString();
    }

    private static String padRight(String value, int width) {
        StringBuilder builder = new StringBuilder(value);
        while (builder.length() < width) {
            builder.append(' ');
        }
        return builder.toString();
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
