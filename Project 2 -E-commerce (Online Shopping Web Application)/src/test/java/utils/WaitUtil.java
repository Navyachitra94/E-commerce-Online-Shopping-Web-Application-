package utils;


import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;


import java.time.Duration;


public class WaitUtil {
public static WebElement waitForElementVisible(WebDriver driver, WebElement element, int seconds) {
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(seconds));
return wait.until(ExpectedConditions.visibilityOf(element));
}
}