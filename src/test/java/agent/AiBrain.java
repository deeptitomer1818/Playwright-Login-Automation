package agent;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;

public class AiBrain {

    private static final String API_KEY = System.getenv("GEMINI_API_KEY");
    private static final String ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-lite-latest:generateContent";

    // Ask Gemini to give us 3 login test cases in JSON format
    public static JSONArray generateTestCases(String url) {
        String prompt = "Generate 3 login test cases for " + url + ". "
                + "Include: 1 valid login (username: student, password: Password123, expectedResult: PASS), "
                + "1 invalid password (expectedResult: FAIL), "
                + "and 1 empty username and password (expectedResult: FAIL). "
                + "Return only a raw JSON array, no markdown or backticks. "
                + "Use keys: testName, username, password, expectedResult.";

        String rawText = sendRequest(prompt);
        String cleanJson = rawText.replace("```json", "").replace("```", "").trim();
        return new JSONArray(cleanJson);
    }

    // Ask for a short one-line note when a test fails or shows an error
    public static String getFailureReason(String testName, String actualMsg) {
        String prompt = "Write one short sentence explaining why the login test '" + testName
                + "' got this message: " + actualMsg;

        return sendRequest(prompt);
    }

    // Common method to call the Gemini API
    private static String sendRequest(String prompt) {
        if (API_KEY == null || API_KEY.isEmpty()) {
            throw new RuntimeException("GEMINI_API_KEY is missing. Please add it in Eclipse Run Configurations -> Environment.");
        }

        JSONObject textPart = new JSONObject().put("text", prompt);
        JSONObject content = new JSONObject().put("parts", new JSONArray().put(textPart));
        JSONObject body = new JSONObject().put("contents", new JSONArray().put(content));

        Response res = RestAssured.given()
        		.urlEncodingEnabled(false)
                .header("Content-Type", "application/json")
                .queryParam("key", API_KEY)
                .body(body.toString())
                .post(ENDPOINT);

        if (res.getStatusCode() != 200) {
            System.out.println("API failed with status: " + res.getStatusLine());
            System.out.println("Response body: " + res.getBody().asString());
            throw new RuntimeException("Could not get response from Gemini API.");
        }

        return res.jsonPath().getString("candidates[0].content.parts[0].text").trim();
    }
}
