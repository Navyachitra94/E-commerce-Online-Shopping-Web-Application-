package utils;



import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.edge.EdgeDriver;


import java.time.Duration;


public class DriverFactory {
private static ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();


public static WebDriver initDriver(String browser) {
WebDriver driver;
if (browser == null) browser = System.getProperty("browser", "chrome");


switch (browser.toLowerCase()) {
case "firefox":
WebDriverManager.firefoxdriver().setup();
driver = new FirefoxDriver();
break;
case "edge":
WebDriverManager.edgedriver().setup();
driver = new EdgeDriver();
break;
default:
WebDriverManager.chromedriver().setup();
ChromeOptions options = new ChromeOptions();
options.addArguments("--start-maximized");
driver = new ChromeDriver(options);
break;
}
driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
tlDriver.set(driver);
return getDriver();
}


public static synchronized WebDriver getDriver() {
return tlDriver.get();
}


public static void quitDriver() {
if (tlDriver.get() != null) {
tlDriver.get().quit();
tlDriver.remove();
}
}
}