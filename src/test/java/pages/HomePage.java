package pages;

import com.microsoft.playwright.Page;

public class HomePage {
    private Page page;

    public HomePage(Page page) {
        this.page = page;
    }

    public String getSuccessHeading() {
        return page.locator(".post-title").textContent();
    }

    public void logout() {
        page.getByText("Log out").click();
    }
}