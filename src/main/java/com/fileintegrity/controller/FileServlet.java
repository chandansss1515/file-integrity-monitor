package com.fileintegrity.controller;

// FileServlet.java (adapted as Spring MVC Controller)
// Handles HTTP GET requests from browser - like a real Servlet's doGet()
// Routes: /, /scan, /all, /filter, /sort, /clear, /count

import com.fileintegrity.model.FileRecord;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
public class FileServlet {

    // Shared ArrayList - used by all routes (simulates the shared records list)
    private static final ArrayList<FileRecord> records = new ArrayList<>();
    private static final Random rand = new Random();
    private static int idCounter = 1;

    // ── FILE LOG TEMPLATES ────────────────────────────────────────────────────
    private static final String[] logs = {
        "MODIFIED: /etc/passwd - Hash mismatch detected",
        "DELETED: /var/log/syslog - File removed unexpectedly",
        "CORRUPTED: /home/user/config.cfg - Checksum failed",
        "UNAUTHORISED: /etc/sudoers - Permission change detected",
        "MODIFIED: /bin/bash - Binary file tampered",
        "DELETED: /etc/hosts - Critical file missing",
        "CORRUPTED: /usr/lib/libssl.so - Integrity check failed",
        "UNAUTHORISED: /root/.bashrc - Unexpected write access",
        "MODIFIED: /etc/crontab - Scheduled task altered",
        "CORRUPTED: /var/lib/dpkg/status - Package database damaged",
        "DELETED: /home/user/.ssh/authorized_keys - SSH key removed",
        "UNAUTHORISED: /etc/shadow - Password file accessed"
    };

    // ── ROUTES ────────────────────────────────────────────────────────────────

    // Home / Dashboard
    @GetMapping("/")
    @ResponseBody
    public String dashboard() {
        return buildDashboardPage();
    }

    // Scan - generates a new random alert
    @GetMapping("/scan")
    @ResponseBody
    public String scan() {
        String log = logs[rand.nextInt(logs.length)];
        String id  = String.format("F%03d", idCounter++);
        records.add(new FileRecord(id, log));
        return buildScanResultPage(records.get(records.size() - 1));
    }

    // Show all records
    @GetMapping("/all")
    @ResponseBody
    public String all() {
        return buildAllRecordsPage();
    }

    // Filter by status
    @GetMapping("/filter")
    @ResponseBody
    public String filter(@RequestParam(defaultValue = "MODIFIED") String status) {
        return buildFilterPage(status.toUpperCase());
    }

    // Sort by ID
    @GetMapping("/sort")
    @ResponseBody
    public String sort() {
        Collections.sort(records, (a, b) -> a.fileId.compareTo(b.fileId));
        return buildAllRecordsPage();
    }

    // Clear all records
    @GetMapping("/clear")
    @ResponseBody
    public String clear() {
        records.clear();
        idCounter = 1;
        return buildClearedPage();
    }

    // Count - plain text
    @GetMapping("/count")
    @ResponseBody
    public ResponseEntity<String> count() {
        return ResponseEntity.ok("Total Records: " + records.size());
    }

    // ── PAGE BUILDERS ─────────────────────────────────────────────────────────

    private String buildDashboardPage() {
        int modified     = countByStatus("MODIFIED");
        int deleted      = countByStatus("DELETED");
        int corrupted    = countByStatus("CORRUPTED");
        int unauthorised = countByStatus("UNAUTHORISED");

        return htmlHead("File Integrity Monitor — Dashboard") +
            "<div class='hero'>" +
              "<div class='hero-icon'>🛡️</div>" +
              "<div>" +
                "<h1>File Integrity Monitor</h1>" +
                "<p class='sub'>Real-time threat detection &amp; file system surveillance</p>" +
              "</div>" +
            "</div>" +

            "<div class='stats'>" +
              statCard("Total Alerts",  String.valueOf(records.size()), "#4f8ef7", "📋") +
              statCard("Modified",      String.valueOf(modified),       "#e65100", "✏️") +
              statCard("Deleted",       String.valueOf(deleted),        "#c62828", "🗑️") +
              statCard("Corrupted",     String.valueOf(corrupted),      "#ad1457", "⚠️") +
              statCard("Unauthorised",  String.valueOf(unauthorised),   "#f9a825", "🔒") +
            "</div>" +

            "<div class='action-section'>" +
              "<h2 class='section-title'>Actions</h2>" +
              "<div class='action-grid'>" +
                actionBtn("/scan",  "🔍 Scan File",       "Simulate a new file integrity scan", "btn-scan") +
                actionBtn("/all",   "📄 View All Records","See all integrity alerts in a table", "btn-view") +
                actionBtn("/sort",  "🔢 Sort by ID",      "Sort all records alphabetically",    "btn-sort") +
                actionBtn("/clear", "🗑️ Clear Log",       "Remove all records from memory",     "btn-clear") +
              "</div>" +
            "</div>" +

            "<div class='filter-section'>" +
              "<h2 class='section-title'>Filter by Status</h2>" +
              "<div class='filter-btns'>" +
                "<a href='/filter?status=MODIFIED'     class='filter-tag modified'>MODIFIED</a>" +
                "<a href='/filter?status=DELETED'      class='filter-tag deleted'>DELETED</a>" +
                "<a href='/filter?status=CORRUPTED'    class='filter-tag corrupted'>CORRUPTED</a>" +
                "<a href='/filter?status=UNAUTHORISED' class='filter-tag unauthorised'>UNAUTHORISED</a>" +
              "</div>" +
            "</div>" +

            "<div class='info-banner'>" +
              "<span>ℹ️</span>" +
              "<span>Click <strong>Scan File</strong> to simulate a new file integrity alert. All data is stored in memory.</span>" +
            "</div>" +

            htmlFoot();
    }

    private String buildScanResultPage(FileRecord r) {
        String badgeColor = statusColor(r.status);
        return htmlHead("Scan Complete — " + r.fileId) +
            backBtn() +
            "<div class='alert-banner'>" +
              "<div class='alert-icon'>🚨</div>" +
              "<div>" +
                "<h1>Scan Complete</h1>" +
                "<p class='sub'>A new integrity alert has been raised and logged.</p>" +
              "</div>" +
            "</div>" +

            "<div class='result-card'>" +
              "<div class='result-row'><span class='result-label'>Record ID</span><span class='result-value mono'>" + r.fileId + "</span></div>" +
              "<div class='result-row'><span class='result-label'>Status</span>" +
                "<span class='status-badge' style='background:" + badgeColor + "'>" + r.status + "</span></div>" +
              "<div class='result-row'><span class='result-label'>File Path</span><span class='result-value mono'>" + r.fileName + "</span></div>" +
              "<div class='result-row'><span class='result-label'>Detail</span><span class='result-value'>" + r.detail + "</span></div>" +
            "</div>" +

            "<div class='action-grid' style='margin-top:24px'>" +
              actionBtn("/scan", "🔍 Scan Again",      "Run another scan",          "btn-scan") +
              actionBtn("/all",  "📄 View All Records","See all alerts",             "btn-view") +
            "</div>" +
            htmlFoot();
    }

    private String buildAllRecordsPage() {
        StringBuffer sb = new StringBuffer();
        sb.append(htmlHead("All Records"));
        sb.append(backBtn());
        sb.append("<div class='page-header'>");
        sb.append("<h1>All Integrity Records</h1>");
        sb.append("<span class='record-count'>" + records.size() + " records</span>");
        sb.append("</div>");

        if (records.isEmpty()) {
            sb.append(emptyState("No records yet", "Click Scan File on the dashboard to generate alerts."));
        } else {
            sb.append("<div class='table-wrap'>");
            sb.append("<table><thead><tr><th>ID</th><th>Status</th><th>File Path</th><th>Detail</th></tr></thead><tbody>");
            for (FileRecord r : records) {
                sb.append(r.toHtmlRow());
            }
            sb.append("</tbody></table></div>");
        }
        sb.append(htmlFoot());
        return sb.toString();
    }

    private String buildFilterPage(String status) {
        StringBuffer sb = new StringBuffer();
        sb.append(htmlHead("Filter: " + status));
        sb.append(backBtn());

        StringBuffer rows = new StringBuffer();
        int count = 0;
        for (FileRecord r : records) {
            if (r.status.equalsIgnoreCase(status)) {
                rows.append(r.toHtmlRow());
                count++;
            }
        }

        String badgeColor = statusColor(status);
        sb.append("<div class='page-header'>");
        sb.append("<h1>Filtered: <span style='color:" + badgeColor + "'>" + status + "</span></h1>");
        sb.append("<span class='record-count'>" + count + " matches</span>");
        sb.append("</div>");

        sb.append("<div class='filter-btns' style='margin-bottom:24px'>");
        sb.append("<a href='/filter?status=MODIFIED'     class='filter-tag modified'>MODIFIED</a>");
        sb.append("<a href='/filter?status=DELETED'      class='filter-tag deleted'>DELETED</a>");
        sb.append("<a href='/filter?status=CORRUPTED'    class='filter-tag corrupted'>CORRUPTED</a>");
        sb.append("<a href='/filter?status=UNAUTHORISED' class='filter-tag unauthorised'>UNAUTHORISED</a>");
        sb.append("</div>");

        if (count == 0) {
            sb.append(emptyState("No matches", "No records with status: " + status));
        } else {
            sb.append("<div class='table-wrap'>");
            sb.append("<table><thead><tr><th>ID</th><th>Status</th><th>File Path</th><th>Detail</th></tr></thead><tbody>");
            sb.append(rows);
            sb.append("</tbody></table></div>");
        }
        sb.append(htmlFoot());
        return sb.toString();
    }

    private String buildClearedPage() {
        return htmlHead("Log Cleared") +
            backBtn() +
            "<div class='cleared-box'>" +
              "<div style='font-size:64px;margin-bottom:16px'>✅</div>" +
              "<h2>Log Cleared Successfully</h2>" +
              "<p style='color:#888;margin-bottom:24px'>All records have been removed. The system is ready for new scans.</p>" +
              "<a href='/scan' class='btn btn-scan'>🔍 Start New Scan</a>" +
            "</div>" +
            htmlFoot();
    }

    // ── HTML HELPERS ──────────────────────────────────────────────────────────

    private String htmlHead(String title) {
        return "<!DOCTYPE html>" +
        "<html lang='en'><head>" +
        "<meta charset='UTF-8'>" +
        "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
        "<title>" + title + " | FIM</title>" +
        "<link href='https://fonts.googleapis.com/css2?family=Space+Mono:wght@400;700&family=DM+Sans:wght@400;500;600;700&display=swap' rel='stylesheet'>" +
        "<style>" +
        ":root{" +
          "--bg:#0d1117;--surface:#161b22;--surface2:#21262d;--border:#30363d;" +
          "--text:#e6edf3;--text2:#8b949e;--accent:#4f8ef7;--accent2:#58a6ff;" +
          "--red:#f85149;--orange:#e65100;--amber:#f9a825;--pink:#ad1457;--green:#3fb950" +
        "}" +
        "*{box-sizing:border-box;margin:0;padding:0}" +
        "body{font-family:'DM Sans',sans-serif;background:var(--bg);color:var(--text);" +
          "min-height:100vh;padding:0 0 48px}" +
        "a{color:inherit;text-decoration:none}" +

        // Topbar
        ".topbar{background:var(--surface);border-bottom:1px solid var(--border);" +
          "padding:14px 32px;display:flex;align-items:center;gap:12px;position:sticky;top:0;z-index:99}" +
        ".topbar-logo{font-family:'Space Mono',monospace;font-size:15px;color:var(--accent2);font-weight:700}" +
        ".topbar-sep{color:var(--border);margin:0 4px}" +
        ".topbar-title{font-size:13px;color:var(--text2)}" +
        ".topbar-dot{width:8px;height:8px;border-radius:50%;background:#3fb950;animation:pulse 2s infinite;margin-left:auto}" +
        ".topbar-live{font-size:12px;color:#3fb950;margin-left:6px}" +
        "@keyframes pulse{0%,100%{opacity:1}50%{opacity:.4}}" +

        ".container{max-width:1100px;margin:0 auto;padding:32px 24px}" +

        // Hero
        ".hero{display:flex;align-items:center;gap:18px;margin-bottom:32px}" +
        ".hero-icon{font-size:48px;line-height:1}" +
        "h1{font-family:'Space Mono',monospace;font-size:26px;color:var(--text);letter-spacing:-0.5px}" +
        ".sub{color:var(--text2);font-size:14px;margin-top:4px}" +

        // Alert banner
        ".alert-banner{display:flex;align-items:center;gap:18px;margin-bottom:32px;" +
          "background:linear-gradient(135deg,#1a0a00,#1c1108);border:1px solid #7c3300;" +
          "border-radius:12px;padding:20px 24px}" +
        ".alert-icon{font-size:40px}" +

        // Stats
        ".stats{display:grid;grid-template-columns:repeat(auto-fit,minmax(140px,1fr));gap:14px;margin-bottom:32px}" +
        ".card{background:var(--surface);border:1px solid var(--border);border-radius:12px;" +
          "padding:18px 20px;border-top:3px solid;transition:transform .15s,box-shadow .15s}" +
        ".card:hover{transform:translateY(-2px);box-shadow:0 8px 24px rgba(0,0,0,.4)}" +
        ".card-icon{font-size:22px;margin-bottom:8px}" +
        ".card .num{font-family:'Space Mono',monospace;font-size:32px;font-weight:700;margin-bottom:4px}" +
        ".card .lbl{font-size:12px;color:var(--text2);text-transform:uppercase;letter-spacing:.5px}" +

        // Section title
        ".section-title{font-size:13px;text-transform:uppercase;letter-spacing:1px;color:var(--text2);" +
          "margin-bottom:14px;font-weight:600}" +

        // Action grid
        ".action-section{margin-bottom:32px}" +
        ".action-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(220px,1fr));gap:14px}" +
        ".action-card{background:var(--surface);border:1px solid var(--border);border-radius:12px;" +
          "padding:18px 20px;display:block;transition:all .15s;cursor:pointer}" +
        ".action-card:hover{border-color:var(--accent);background:var(--surface2)}" +
        ".action-card-title{font-size:15px;font-weight:600;margin-bottom:4px}" +
        ".action-card-desc{font-size:13px;color:var(--text2)}" +

        // Filter tags
        ".filter-section{margin-bottom:32px}" +
        ".filter-btns{display:flex;flex-wrap:wrap;gap:10px}" +
        ".filter-tag{padding:8px 18px;border-radius:999px;font-size:13px;font-weight:600;" +
          "border:1.5px solid;transition:opacity .15s;cursor:pointer}" +
        ".filter-tag:hover{opacity:.8}" +
        ".modified{border-color:#e65100;color:#e65100;background:rgba(230,81,0,.1)}" +
        ".deleted{border-color:#f85149;color:#f85149;background:rgba(248,81,73,.1)}" +
        ".corrupted{border-color:#e040fb;color:#e040fb;background:rgba(224,64,251,.1)}" +
        ".unauthorised{border-color:#f9a825;color:#f9a825;background:rgba(249,168,37,.1)}" +

        // Info banner
        ".info-banner{background:rgba(79,142,247,.08);border:1px solid rgba(79,142,247,.25);" +
          "border-radius:10px;padding:14px 18px;display:flex;gap:10px;align-items:flex-start;" +
          "font-size:13px;color:var(--text2)}" +

        // Result card
        ".result-card{background:var(--surface);border:1px solid var(--border);border-radius:12px;" +
          "overflow:hidden;margin-bottom:24px}" +
        ".result-row{display:flex;align-items:center;padding:14px 20px;border-bottom:1px solid var(--border)}" +
        ".result-row:last-child{border-bottom:none}" +
        ".result-label{min-width:120px;font-size:13px;color:var(--text2);font-weight:500}" +
        ".result-value{font-size:14px;color:var(--text)}" +
        ".mono{font-family:'Space Mono',monospace;font-size:13px}" +
        ".status-badge{display:inline-block;padding:4px 12px;border-radius:999px;font-size:12px;" +
          "font-weight:700;color:#fff;font-family:'Space Mono',monospace}" +

        // Table
        ".page-header{display:flex;align-items:center;justify-content:space-between;margin-bottom:24px}" +
        ".record-count{background:var(--surface2);border:1px solid var(--border);border-radius:999px;" +
          "padding:4px 14px;font-size:13px;color:var(--text2);font-family:'Space Mono',monospace}" +
        ".table-wrap{border-radius:12px;overflow:hidden;border:1px solid var(--border)}" +
        "table{width:100%;border-collapse:collapse;background:var(--surface)}" +
        "thead tr{background:var(--surface2)}" +
        "th{padding:13px 16px;text-align:left;font-size:12px;text-transform:uppercase;" +
          "letter-spacing:.5px;color:var(--text2);font-weight:600;border-bottom:1px solid var(--border)}" +
        "td{padding:12px 16px;font-size:13px;border-bottom:1px solid var(--border)}" +
        "tbody tr:last-child td{border-bottom:none}" +
        "tbody tr:hover td{background:var(--surface2)}" +
        "td:first-child{font-family:'Space Mono',monospace;color:var(--text2);font-size:12px}" +

        // Empty state
        ".empty-state{text-align:center;padding:64px 24px;background:var(--surface);" +
          "border:1px solid var(--border);border-radius:12px}" +
        ".empty-state .icon{font-size:48px;margin-bottom:16px}" +
        ".empty-state h3{font-size:16px;margin-bottom:8px}" +
        ".empty-state p{color:var(--text2);font-size:14px}" +

        // Cleared page
        ".cleared-box{text-align:center;padding:80px 24px}" +

        // Buttons
        ".btn{display:inline-flex;align-items:center;gap:8px;padding:10px 20px;border-radius:8px;" +
          "font-size:14px;font-weight:600;border:none;cursor:pointer;transition:opacity .15s}" +
        ".btn:hover{opacity:.85}" +
        ".btn-scan{background:var(--accent);color:#fff}" +
        ".btn-back{background:var(--surface2);color:var(--text);border:1px solid var(--border);margin-bottom:24px;display:inline-flex}" +

        // Responsive
        "@media(max-width:600px){h1{font-size:20px}.stats{grid-template-columns:1fr 1fr}" +
          ".container{padding:16px 14px}.topbar{padding:12px 16px}}" +
        "</style></head><body>" +

        "<div class='topbar'>" +
          "<span class='topbar-logo'>FIM</span>" +
          "<span class='topbar-sep'>|</span>" +
          "<span class='topbar-title'>File Integrity Monitor</span>" +
          "<span class='topbar-dot'></span><span class='topbar-live'>LIVE</span>" +
        "</div>" +
        "<div class='container'>";
    }

    private String htmlFoot() {
        return "<div style='margin-top:48px;text-align:center;color:var(--text2);font-size:12px;" +
               "font-family:Space Mono,monospace;border-top:1px solid var(--border);padding-top:24px'>" +
               "File Integrity Monitor &mdash; Servlet-based Web Dashboard &mdash; Java Spring Boot" +
               "</div></div></body></html>";
    }

    private String backBtn() {
        return "<a href='/' class='btn btn-back'>← Back to Dashboard</a><br><br>";
    }

    private String statCard(String label, String value, String color, String icon) {
        return "<div class='card' style='border-top-color:" + color + "'>" +
               "<div class='card-icon'>" + icon + "</div>" +
               "<div class='num' style='color:" + color + "'>" + value + "</div>" +
               "<div class='lbl'>" + label + "</div>" +
               "</div>";
    }

    private String actionBtn(String href, String title, String desc, String cls) {
        return "<a href='" + href + "' class='action-card'>" +
               "<div class='action-card-title'>" + title + "</div>" +
               "<div class='action-card-desc'>" + desc + "</div>" +
               "</a>";
    }

    private String emptyState(String heading, String message) {
        return "<div class='empty-state'>" +
               "<div class='icon'>📭</div>" +
               "<h3>" + heading + "</h3>" +
               "<p>" + message + "</p>" +
               "</div>";
    }

    private String statusColor(String status) {
        switch (status) {
            case "MODIFIED":     return "#e65100";
            case "DELETED":      return "#f85149";
            case "CORRUPTED":    return "#e040fb";
            case "UNAUTHORISED": return "#f9a825";
            default:             return "#8b949e";
        }
    }

    private int countByStatus(String status) {
        int count = 0;
        for (FileRecord r : records) {
            if (r.status.equals(status)) count++;
        }
        return count;
    }
}
