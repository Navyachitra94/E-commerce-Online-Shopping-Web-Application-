package test;

import Pages.HomePage;
import Pages.LoginPage;
import utils.BaseTest;
import utils.TestListener;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import org.openqa.selenium.Alert;
import org.openqa.selenium.Dimension;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;
@Listeners(TestListener.class)
public class TC003_UIFunctionalitys extends BaseTest {

    // 1) Logout Functionality
	@Test(priority = 1)
	public void testLogoutAfterLogin() throws InterruptedException {
	    HomePage home = new HomePage(driver);

	    // Click Login button
	    home.clickLogin();

	    // Enter username and password
	    LoginPage login = new LoginPage(driver);
	    login.enterUsername("lemo098764@gmail.com");  // make sure this is a valid user
	    login.enterPassword("Pass@123");
	    login.submit();

	
	    WebDriverWait wait = new WebDriverWait(driver, java.time.Duration.ofSeconds(10));

	    
	    WebElement logoutBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("logout2")));

	   
	    Assert.assertTrue(logoutBtn.isDisplayed(), "Logout button should be visible after login.");

	    // Click logout
	    logoutBtn.click();

	   
	    WebElement loginBtn = driver.findElement(By.id("login2"));
	    Assert.assertTrue(loginBtn.isDisplayed(), "Login button should be visible after logout.");
	}

    // 2) Check alignment of product tiles
    @Test(priority = 2)
    public void testProductTileAlignment() {
        WebElement card1 = driver.findElements(By.cssSelector(".card")).get(0);
        WebElement card2 = driver.findElements(By.cssSelector(".card")).get(1);
        WebElement card3 = driver.findElements(By.cssSelector(".card")).get(2);

        int h1 = card1.getSize().getHeight();
        int h2 = card2.getSize().getHeight();
        int h3 = card3.getSize().getHeight();

        Assert.assertEquals(h1, h2, "Card heights should match");
        Assert.assertEquals(h2, h3, "Card heights should match");
    }

    // 3) Check visibility of action buttons
    @Test(priority = 3)
    public void testActionButtonsVisibility() {
        HomePage home = new HomePage(driver);

        Assert.assertTrue(driver.findElement(By.id("login2")).isDisplayed(), "Login button should be visible.");
        Assert.assertTrue(driver.findElement(By.id("signin2")).isDisplayed(), "Sign up button should be visible.");

        String firstProduct = driver.findElements(By.cssSelector(".card-title a")).get(0).getText();
        home.openProduct(firstProduct);

        Assert.assertTrue(driver.findElement(By.linkText("Add to cart")).isDisplayed(), "Add to cart should be visible.");
    }

    // 4) Check font consistency (simple check that fonts are present)
    @Test(priority = 4)
    public void testFontConsistency() {
   
        String navFont = driver.findElement(By.cssSelector(".navbar-brand"))
                .getCssValue("font-family");
        String productFont = driver.findElements(By.cssSelector(".card-title a"))
                .get(0).getCssValue("font-family");

        
        Assert.assertNotNull(navFont, "Navbar font-family should not be null");
        Assert.assertTrue(navFont.trim().length() > 0, "Navbar font-family should be present");

        Assert.assertNotNull(productFont, "Product title font-family should not be null");
        Assert.assertTrue(productFont.trim().length() > 0, "Product title font-family should be present");
    }

    // 5) Check alert on Add to Cart
    @Test(priority = 5)
    public void testAddToCartAlert() throws InterruptedException {
        HomePage home = new HomePage(driver);

        String name = driver.findElements(By.cssSelector(".card-title a")).get(0).getText();
        home.openProduct(name);

        driver.findElement(By.linkText("Add to cart")).click();

        Thread.sleep(1500);

        
        Alert alert = driver.switchTo().alert();
        Assert.assertTrue(alert.getText().length() > 0, "Alert should have text");
        alert.accept();
    }

    // 6) Responsive test - no horizontal scroll
    @Test(priority = 6)
    public void testNoHorizontalScroll() {
        driver.manage().window().setSize(new Dimension(400, 800));

        int scrollWidth = driver.findElement(By.tagName("body")).getSize().getWidth();
        int viewWidth = driver.manage().window().getSize().getWidth();

        Assert.assertTrue(scrollWidth <= viewWidth, "Page should not require horizontal scrolling on small screens.");
    }
}
