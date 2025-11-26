package test;

import com.aventstack.extentreports.Status;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import Pages.HomePage;
import Pages.LoginPage;
import utils.BaseTest;
import utils.ExcelUtil;
import utils.ExtentReport;
import utils.TestListener;

import java.time.Duration;


@Listeners(TestListener.class)
public class TC001_LoginFunctionality extends BaseTest {

    private static final Duration WAIT_TIMEOUT = Duration.ofSeconds(10);

    // -----------------------
    // Data provider (Excel)
    // -----------------------
    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        // ExcelUtil closes automatically (AutoCloseable)
        try (ExcelUtil excel = new ExcelUtil("demoblaze_testdata.xlsx", "Login")) {
            return excel.getSheetDataAsObjectArray();
        }
    }

    // -----------------------
    // TC-LOGIN-001 / TC-LOGIN-002
    // Data-driven: success / fail
    // -----------------------
    @Test(dataProvider = "loginData", description = "TC-LOGIN: login with various credentials (data-driven)")
    public void login_with_various_credentials(String username, String password, String expectedResult) {
        // Log test start
        ExtentReport.getTest().log(Status.INFO, "Starting test for user: " + username);

        HomePage home = new HomePage(driver);
        home.clickLogin();

        // Wait for login modal / username field visible
        WebDriverWait wait = new WebDriverWait(driver, WAIT_TIMEOUT);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginusername")));
        ExtentReport.getTest().log(Status.INFO, "Login modal opened");

        LoginPage login = new LoginPage(driver);
        login.enterUsername(username);
        ExtentReport.getTest().log(Status.INFO, "Entered username: " + username);
        login.enterPassword(password);
        ExtentReport.getTest().log(Status.INFO, "Entered password: ****");
        login.submit();
        ExtentReport.getTest().log(Status.INFO, "Clicked login");

        // Wait a bit for either logout to appear or an alert to show
        try {
            // If expected success, wait for logout
            if ("success".equalsIgnoreCase(expectedResult)) {
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("logout2")));
                boolean loggedIn = driver.findElements(By.id("logout2")).size() > 0;
                Assert.assertTrue(loggedIn, "Expected logout button after successful login");
                ExtentReport.getTest().log(Status.PASS, "Login succeeded for: " + username);
            } else {
                // For failure, demoblaze typically shows alert - wait for alert
                try {
                    wait.until(ExpectedConditions.alertIsPresent());
                    Alert a = driver.switchTo().alert();
                    String msg = a.getText();
                    a.accept();
                    ExtentReport.getTest().log(Status.INFO, "Failure alert shown: " + msg);
                    Assert.assertTrue(msg.length() > 0, "Alert present but empty");
                } catch (Exception alertEx) {
                    // If no alert, ensure logout is not present
                    boolean loggedIn = driver.findElements(By.id("logout2")).size() > 0;
                    Assert.assertFalse(loggedIn, "Expected login to fail but user appears logged in");
                    ExtentReport.getTest().log(Status.PASS, "Login failure path validated (no alert) for: " + username);
                }
            }
        } catch (AssertionError ae) {
            ExtentReport.getTest().log(Status.FAIL, "Assertion failed: " + ae.getMessage());
            throw ae; // rethrow for TestNG / listener
        } catch (Exception e) {
            ExtentReport.getTest().log(Status.FAIL, "Unexpected exception: " + e.getMessage());
            throw e;
        }
    }

    // -----------------------
    // TC-LOGIN-003: Empty fields validation / alert
    // -----------------------
    @Test(description = "TC-LOGIN: submitting empty username and password should show validation or alert")
    public void login_with_empty_fields_shows_validation_or_alert() {
        HomePage home = new HomePage(driver);
        home.clickLogin();

        WebDriverWait wait = new WebDriverWait(driver, WAIT_TIMEOUT);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginusername")));

        LoginPage login = new LoginPage(driver);
        login.enterUsername("");
        login.enterPassword("");
        login.submit();

        // Check for alert OR modal still visible (inline validation)
        try {
            wait.until(ExpectedConditions.alertIsPresent());
            Alert a = driver.switchTo().alert();
            String msg = a.getText();
            a.accept();
            ExtentReport.getTest().log(Status.PASS, "Alert shown for empty fields: " + msg);
            Assert.assertTrue(msg.length() > 0);
        } catch (Exception ex) {
            // no alert -> modal should remain visible (login not processed)
            boolean modalVisible = driver.findElements(By.id("logInModal")).size() > 0
                    && driver.findElement(By.id("logInModal")).isDisplayed();
            Assert.assertTrue(modalVisible, "Expected login modal to remain open or show validation for empty fields");
            ExtentReport.getTest().log(Status.PASS, "Inline validation/modal retained for empty fields");
        }
    }

    // -----------------------
    // TC-LOGIN-004: Invalid email format
    // -----------------------
    @Test(description = "TC-LOGIN: invalid email format should not allow login")
    public void login_with_invalid_email_format() {
        HomePage home = new HomePage(driver);
        home.clickLogin();

        WebDriverWait wait = new WebDriverWait(driver, WAIT_TIMEOUT);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginusername")));

        LoginPage login = new LoginPage(driver);
        login.enterUsername("user.com");
        login.enterPassword("anyPass");
        login.submit();

        // Validate failure path (either alert or not logged in)
        try {
            wait.until(ExpectedConditions.alertIsPresent());
            Alert a = driver.switchTo().alert();
            String msg = a.getText();
            a.accept();
            ExtentReport.getTest().log(Status.PASS, "Invalid format alert: " + msg);
            Assert.assertTrue(msg.length() > 0);
        } catch (Exception ex) {
            // No alert -> ensure not logged in
            boolean loggedIn = driver.findElements(By.id("logout2")).size() > 0;
            Assert.assertFalse(loggedIn, "Expected invalid email format to prevent login");
            ExtentReport.getTest().log(Status.PASS, "Invalid email format did not allow login (no alert)");
        }
    }

    // -----------------------
    // TC-LOGIN-005: Password masking (type="password")
    // -----------------------
    @Test(description = "TC-LOGIN: password field should mask input")
    public void password_field_should_mask_input() {
        HomePage home = new HomePage(driver);
        home.clickLogin();

        WebDriverWait wait = new WebDriverWait(driver, WAIT_TIMEOUT);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginpassword")));

        WebElement pwd = driver.findElement(By.id("loginpassword"));
        String typeAttr = pwd.getAttribute("type");
        Assert.assertEquals(typeAttr, "password", "Password field must be of type 'password' to mask input");
        ExtentReport.getTest().log(Status.PASS, "Password field is masked (type='password')");
    }

    // -----------------------
    // Helper
    // -----------------------
    private boolean isAlertPresent() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (NoAlertPresentException ex) {
            return false;
        }
    }
}
