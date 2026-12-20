package agent;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Scanner;

public class QaAgentRunner {

    public static void main(String[] args) throws IOException {
        String url = "https://practicetestautomation.com/practice-test-login/";

        // Step 1: Get test cases from Gemini
        System.out.println("Getting login test cases...");
        JSONArray tests = AiBrain.generateTestCases(url);

        System.out.println("\nTest cases ready:");
        System.out.println(tests.toString(2));

        // Step 2: Ask user before launching the browser
        Scanner sc = new Scanner(System.in);
        System.out.print("\nRun these tests in Chromium? (yes/no): ");
        String answer = sc.nextLine();
        sc.close();

        if (!answer.equalsIgnoreCase("yes")) {
            System.out.println("Run cancelled. No browser launched.");
            return;
        }

        // Step 3: Run each test case in Playwright
        System.out.println("\nStarting browser execution...");
        StringBuilder rows = new StringBuilder();

        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(false)
            );
            Page page = browser.newPage();

            for (int i = 0; i < tests.length(); i++) {
                JSONObject tc = tests.getJSONObject(i);
                String name = tc.getString("testName");
                String user = tc.getString("username");
                String pass = tc.getString("password");
                String expected = tc.getString("expectedResult");

                System.out.println("Running: " + name);

                page.navigate(url);
                page.fill("#username", user);
                page.fill("#password", pass);
                page.click("#submit");
                page.waitForTimeout(1000);

                String actualResult;
                String actualMsg;
                String note = "Worked as expected.";

                if (page.url().contains("logged-in-successfully")) {
                    actualResult = "PASS";
                    actualMsg = "Logged in successfully";
                } else {
                    actualResult = "FAIL";
                    actualMsg = page.locator("#error").textContent().trim();
                    note = AiBrain.getFailureReason(name, actualMsg);
                }

                String status = actualResult.equalsIgnoreCase(expected) ? "PASS" : "FAIL";
                String cssClass = status.equals("PASS") ? "pass" : "fail";

                rows.append("<tr>")
                    .append("<td>").append(name).append("</td>")
                    .append("<td>").append(user).append("</td>")
                    .append("<td>").append(expected).append("</td>")
                    .append("<td>").append(actualMsg).append("</td>")
                    .append("<td class='").append(cssClass).append("'>").append(status).append("</td>")
                    .append("<td>").append(note).append("</td>")
                    .append("</tr>");
            }
            browser.close();
        }

        // Step 4: Save HTML report
        ReportWriter.saveReport(rows.toString());
        System.out.println("Done!");
    }
}
