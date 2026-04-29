package com.fileintegrity.model;

// FileRecord.java
// Data model class representing a single file integrity alert

public class FileRecord {
    public String fileId;
    public String status;
    public String fileName;
    public String detail;

    // Constructor - parses a log string like "MODIFIED: /etc/passwd - Hash mismatch detected"
    public FileRecord(String fileId, String log) {
        this.fileId = fileId;

        // Extract status using substring (before first colon)
        this.status = log.substring(0, log.indexOf(":")).trim();

        // Extract rest after colon
        String rest = log.substring(log.indexOf(":") + 2).trim();

        // Split into filename and detail using " - "
        if (rest.contains(" - ")) {
            this.fileName = rest.substring(0, rest.indexOf(" - ")).trim();
            this.detail   = rest.substring(rest.indexOf(" - ") + 3).trim();
        } else {
            this.fileName = rest;
            this.detail   = "No detail";
        }
    }

    // toString using StringBuffer
    public String toString() {
        StringBuffer sb = new StringBuffer();
        sb.append("ID: ").append(fileId)
          .append(" | STATUS: ").append(status)
          .append(" | FILE: ").append(fileName)
          .append(" | INFO: ").append(detail);
        return sb.toString();
    }

    // Convert record to HTML row for servlet response
    public String toHtmlRow() {
        String color;
        switch (status) {
            case "MODIFIED":     color = "#e65100"; break;
            case "DELETED":      color = "#c62828"; break;
            case "CORRUPTED":    color = "#ad1457"; break;
            case "UNAUTHORISED": color = "#f9a825"; break;
            default:             color = "#333333";
        }
        return "<tr>" +
               "<td>" + fileId + "</td>" +
               "<td style='color:" + color + ";font-weight:bold'>" + status + "</td>" +
               "<td>" + fileName + "</td>" +
               "<td>" + detail + "</td>" +
               "</tr>";
    }

    public String toPlainText() {
        return fileId + " | " + status + " | " + fileName + " | " + detail;
    }
}
