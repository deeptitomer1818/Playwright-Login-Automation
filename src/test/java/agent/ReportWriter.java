package agent;

import java.io.FileWriter;
import java.io.IOException;

public class ReportWriter {

    // Save the final test results as a simple HTML table
    public static void saveReport(String rowsHtml) throws IOException {
        String html = "<html><head><title>QA Test Report</title>"
                + "<style>"
                + "body { font-family: Arial, sans-serif; background: #111; color: #fff; padding: 20px; }"
                + "table { width: 100%; border-collapse: collapse; background: #1c1c1c; }"
                + "th, td { border: 1px solid #333; padding: 10px; text-align: left; }"
                + "th { background: #86bc25; color: #000; }"
                + ".pass { color: #86bc25; font-weight: bold; }"
                + ".fail { color: #ff4d4d; font-weight: bold; }"
                + "</style></head><body>"
                + "<h2>Login Test Execution Report</h2>"
                + "<table><tr>"
                + "<th>Test Case</th><th>Username</th><th>Expected</th>"
                + "<th>Actual Result</th><th>Status</th><th>Notes</th>"
                + "</tr>" + rowsHtml + "</table></body></html>";

        FileWriter writer = new FileWriter("qa-agent-report.html");
        writer.write(html);
        writer.close();

        System.out.println("\nReport saved to qa-agent-report.html");
    }
}   