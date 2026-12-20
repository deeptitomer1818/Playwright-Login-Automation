# Human-in-the-Loop AI QA Agent

A lightweight Java test automation POC that uses the Google Gemini API to generate login test cases, asks for human approval before launching the browser, runs the tests using Playwright, and generates a clean HTML execution report with AI-written failure notes.

## Tech Stack
- **Language:** Java
- **UI Automation:** Playwright (Chromium)
- **API Client:** REST Assured
- **Build Tool:** Maven
- **AI Model:** Google Gemini API (`gemini-flash-lite-latest`)
- **JSON Parsing:** `org.json`

## Project Structure
- `src/test/java/agent/AiBrain.java` – Calls the Gemini API to generate JSON test cases and short failure explanations.
- `src/test/java/agent/QaAgentRunner.java` – Main runner that handles human approval (`yes/no`), executes tests in Playwright, and collects results.
- `src/test/java/agent/ReportWriter.java` – Generates the final HTML report (`qa-agent-report.html`).

## How It Works
1. **Generate:** Fetches 3 core login test cases (Valid Login, Invalid Password, Empty Credentials) in JSON format from Gemini.
2. **Approve (Human-in-the-Loop):** Prints the test cases in the console and waits for the user to type `yes` before opening the browser.
3. **Execute:** Launches Chromium via Playwright, fills in the credentials on `practicetestautomation.com/practice-test-login/`, and verifies the actual outcome.
4. **Report:** Adds a short 1-line AI explanation for any error message and saves the results to `qa-agent-report.html`.

## How to Run Locally
1. Clone this repository and open it in Eclipse / IntelliJ as a Maven project.
2. Set your Gemini API key as an environment variable named `GEMINI_API_KEY`:
   - In Eclipse: Right-click `QaAgentRunner.java` → **Run As** → **Run Configurations...** → **Environment** → **Add...**
   - **Name:** `GEMINI_API_KEY`
   - **Value:** `<your-api-key>`
3. Run `QaAgentRunner.java`.
4. Review the generated test cases in the console and type `yes` to start execution.
5. Refresh the project and open `qa-agent-report.html` in a browser to view the results.

## Security Note
API keys are loaded strictly via `System.getenv("GEMINI_API_KEY")` and are never hardcoded in the source code.

## Phase 2 Roadmap (Planned Enhancements)
- Scale the prompt to generate more edge cases and negative scenarios (10+ tests).
- Extend support beyond login to multi-page flows (signup, search, checkout).
- Add API + UI chaining using REST Assured for dynamic test data setup.
- Integrate with CI/CD pipelines (Jenkins / GitHub Actions).
-