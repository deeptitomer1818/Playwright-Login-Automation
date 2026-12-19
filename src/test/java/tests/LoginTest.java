package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.LoginPage;

public class LoginTest extends BaseTest {

    @Test
    public void verifyLoginAndLogout() {
        LoginPage loginPage = new LoginPage(page);
        loginPage.login("student", "Password123");

        HomePage homePage = new HomePage(page);
        Assert.assertEquals(homePage.getSuccessHeading(), "Logged In Successfully");

        homePage.logout();
    }
}
