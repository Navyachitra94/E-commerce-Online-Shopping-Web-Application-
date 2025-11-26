package test;

import Pages.HomePage;
import utils.BaseTest;
import utils.TestListener;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.List;
import java.util.stream.Collectors;
@Listeners(TestListener.class)
public class TC002_ProductBrowsingandNavigation extends BaseTest {

    // 1) Browse product categories
    @Test
    public void verifyCategoryFiltering() {
        HomePage home = new HomePage(driver);


        List<WebElement> initialEls = driver.findElements(By.cssSelector(".card-title a"));
        Assert.assertTrue(initialEls.size() > 0, "Initial products should be visible on homepage.");
        List<String> initialNames = initialEls.stream().map(WebElement::getText).collect(Collectors.toList());

        // click category (Phones)
        home.clickCategory("Phones");

        // re-collect product names after category click
        List<WebElement> phonesEls = driver.findElements(By.cssSelector(".card-title a"));
        Assert.assertTrue(phonesEls.size() > 0, "Phones category should display products.");
        List<String> phoneNames = phonesEls.stream().map(WebElement::getText).collect(Collectors.toList());

        // simple check: lists should not be exactly equal (works with older TestNG)
        Assert.assertFalse(initialNames.equals(phoneNames), "Product list should change after selecting Phones.");
    }

    // 2) View product details 
    @Test
    public void verifyProductDetailPage() {
        HomePage home = new HomePage(driver);

     
        List<WebElement> items = driver.findElements(By.cssSelector(".card-title a"));
        Assert.assertTrue(items.size() > 0, "Products must be visible on homepage.");

        String productToOpen = items.get(0).getText().trim();
        home.openProduct(productToOpen);

        
        List<WebElement> titleEl = driver.findElements(By.cssSelector("h2.name"));
        Assert.assertTrue(titleEl.size() > 0, "Product title should be present on detail page.");
        Assert.assertEquals(titleEl.get(0).getText().trim(), productToOpen, "Detail page title should match clicked product.");

        List<WebElement> priceEl = driver.findElements(By.cssSelector(".price-container"));
        Assert.assertTrue(priceEl.size() > 0 && priceEl.get(0).isDisplayed(), "Product price should be visible.");

        List<WebElement> imgEl = driver.findElements(By.cssSelector("#imgp img"));
        Assert.assertTrue(imgEl.size() > 0 && imgEl.get(0).isDisplayed(), "Product image should be visible.");
    }

    // 3) Verify Home navigation
    @Test
    public void verifyHomeNavigation() {
        HomePage home = new HomePage(driver);

        
        home.clickCategory("Laptops");
        List<WebElement> laptops = driver.findElements(By.cssSelector(".card-title a"));
        Assert.assertTrue(laptops.size() > 0, "Laptops category should display products.");

       
        List<WebElement> homeLinks = driver.findElements(By.linkText("Home"));
        if (homeLinks.size() > 0 && homeLinks.get(0).isDisplayed()) {
            homeLinks.get(0).click();
        } else {
           
            List<WebElement> brand = driver.findElements(By.cssSelector("a.navbar-brand"));
            Assert.assertTrue(brand.size() > 0, "Navbar brand should exist as a fallback to return home.");
            brand.get(0).click();
        }

      
        List<WebElement> allProductsAfterHome = driver.findElements(By.cssSelector(".card-title a"));
        Assert.assertTrue(allProductsAfterHome.size() > 0, "Homepage should show products after navigation.");
    }
}
