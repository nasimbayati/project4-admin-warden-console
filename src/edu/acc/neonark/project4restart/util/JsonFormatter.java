package edu.acc.neonark.project4restart.util;

// ============================================================
// Utility  : JsonFormatter.java
// Description: Formats linked hash map payloads as readable JSON
//              text for the simulated client request output.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public final class JsonFormatter {
    private JsonFormatter() {
    }

    // --------------------------------------------------------
    // OUTPUT: Render a deterministic pretty JSON payload
    // --------------------------------------------------------
    public static String pretty(LinkedHashMap<String, Object> payload) {
        StringBuilder builder = new StringBuilder();
        builder.append("{\n");
        Iterator<Map.Entry<String, Object>> iterator = payload.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Object> entry = iterator.next();
            builder.append("  \"").append(entry.getKey()).append("\": ");
            builder.append(formatValue(entry.getValue()));
            if (iterator.hasNext()) {
                builder.append(",");
            }
            builder.append("\n");
        }
        builder.append("}");
        return builder.toString();
    }

    // --------------------------------------------------------
    // PRIVATE HELPER: Format a single JSON value
    // --------------------------------------------------------
    private static String formatValue(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        return "\"" + escape(String.valueOf(value)) + "\"";
    }

    // --------------------------------------------------------
    // PRIVATE HELPER: Escape backslashes and quotes safely
    // --------------------------------------------------------
    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
