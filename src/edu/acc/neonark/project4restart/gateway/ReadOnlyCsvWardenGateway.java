package edu.acc.neonark.project4restart.gateway;

// ============================================================
// Gateway  : ReadOnlyCsvWardenGateway.java
// Description: Reads Warden and certification snapshot data
//              from CSV files. Enforces exact header matching
//              and safe parsing while never writing back to the
//              snapshot files.
// Author   : Nasim Bayati
// Date     : 2026-04-21
// ============================================================

import edu.acc.neonark.project4restart.domain.CertificationRecord;
import edu.acc.neonark.project4restart.domain.WardenRecord;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ReadOnlyCsvWardenGateway implements WardenSnapshotGateway {
    private final Path wardensPath;
    private final Path certificationsPath;

    public ReadOnlyCsvWardenGateway(Path wardensPath, Path certificationsPath) {
        this.wardensPath = wardensPath;
        this.certificationsPath = certificationsPath;
    }

    // --------------------------------------------------------
    // READ: Load Warden rows from the read-only CSV snapshot
    // --------------------------------------------------------
    @Override
    public List<WardenRecord> loadWardens() throws IOException {
        List<String> lines = Files.readAllLines(wardensPath, StandardCharsets.UTF_8);
        verifyHeader(lines, WardenRecord.headers(), wardensPath);

        List<WardenRecord> records = new ArrayList<WardenRecord>();
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).trim().isEmpty()) {
                continue;
            }
            String[] parts = splitRow(lines.get(i), 13, wardensPath, i + 1);
            records.add(new WardenRecord(
                    parseLong(parts[0], wardensPath, i + 1),
                    parts[1],
                    parts[2],
                    parseInt(parts[3], wardensPath, i + 1),
                    parts[4],
                    parts[5],
                    parseInt(parts[6], wardensPath, i + 1),
                    parseInt(parts[7], wardensPath, i + 1),
                    parseInt(parts[8], wardensPath, i + 1),
                    parts[9],
                    parts[10],
                    parts[11],
                    parts[12]
            ));
        }
        return records;
    }

    // --------------------------------------------------------
    // READ: Load certification rows from the read-only snapshot
    // --------------------------------------------------------
    @Override
    public List<CertificationRecord> loadCertifications() throws IOException {
        List<String> lines = Files.readAllLines(certificationsPath, StandardCharsets.UTF_8);
        verifyHeader(lines, CertificationRecord.headers(), certificationsPath);

        List<CertificationRecord> records = new ArrayList<CertificationRecord>();
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).trim().isEmpty()) {
                continue;
            }
            String[] parts = splitRow(lines.get(i), 9, certificationsPath, i + 1);
            records.add(new CertificationRecord(
                    parseLong(parts[0], certificationsPath, i + 1),
                    parseLong(parts[1], certificationsPath, i + 1),
                    parts[2],
                    parts[3],
                    parts[4],
                    parts[5],
                    parts[6],
                    parts[7],
                    parts[8]
            ));
        }
        return records;
    }

    // --------------------------------------------------------
    // PRIVATE HELPER: Enforce exact header alignment
    // --------------------------------------------------------
    private void verifyHeader(List<String> lines, String[] expected, Path source) throws IOException {
        if (lines.isEmpty()) {
            throw new IOException("The file is empty: " + source.getFileName());
        }
        String[] actual = splitRow(lines.get(0), expected.length, source, 1);
        if (!Arrays.equals(actual, expected)) {
            throw new IOException("Unexpected CSV headers in " + source.getFileName()
                    + ". Expected " + Arrays.toString(expected)
                    + " but found " + Arrays.toString(actual) + ".");
        }
    }

    // --------------------------------------------------------
    // PRIVATE HELPER: Split a CSV row and enforce column count
    // --------------------------------------------------------
    private String[] splitRow(String line, int expectedLength, Path source, int lineNumber) throws IOException {
        String[] parts = line.split(",", -1);
        if (parts.length != expectedLength) {
            throw new IOException("Bad CSV row in " + source.getFileName() + " at line " + lineNumber
                    + ". Expected " + expectedLength + " columns but found " + parts.length + ".");
        }
        return parts;
    }

    // --------------------------------------------------------
    // PRIVATE HELPER: Parse a long value with context-rich errors
    // --------------------------------------------------------
    private long parseLong(String raw, Path source, int lineNumber) throws IOException {
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException ex) {
            throw new IOException("Expected a whole number in " + source.getFileName() + " at line "
                    + lineNumber + " but found '" + raw + "'.");
        }
    }

    // --------------------------------------------------------
    // PRIVATE HELPER: Parse an int value with context-rich errors
    // --------------------------------------------------------
    private int parseInt(String raw, Path source, int lineNumber) throws IOException {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            throw new IOException("Expected an integer in " + source.getFileName() + " at line "
                    + lineNumber + " but found '" + raw + "'.");
        }
    }
}
