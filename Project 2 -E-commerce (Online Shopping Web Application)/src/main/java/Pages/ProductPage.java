package Pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductPage {
    private WebDriver driver;

    private By title = By.cssSelector("h2.name");
    private By price = By.cssSelector(".price-container");
    private By image = By.cssSelector("#imgp img");
    private By description = By.cssSelector("#more-information");

    public ProductPage(WebDriver driver) {
        this.driver = driver;
    }

    public String getTitle() {
        return driver.findElement(title).getText().trim();
    }

    public boolean hasPrice() {
        return driver.findElement(price).isDisplayed();
    }

    public boolean hasImage() {
        return driver.findElement(image).isDisplayed();
    }

    public boolean hasDescription() {
        return driver.findElement(description).isDisplayed();
    }
}
