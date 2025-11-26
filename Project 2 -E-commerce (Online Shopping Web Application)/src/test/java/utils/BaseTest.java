package utils;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;


import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;


public class BaseTest {
protected WebDriver driver;
protected Properties prop = new Properties();


@BeforeMethod
public void setUp() throws IOException {
FileInputStream fis = new FileInputStream("src/test/resources/config.properties");
prop.load(fis);
String browser = System.getProperty("browser", prop.getProperty("default.browser"));
driver = DriverFactory.initDriver(browser);
driver.get(prop.getProperty("base.url"));
}


@AfterMethod
public void tearDown() {
DriverFactory.quitDriver();
}
}