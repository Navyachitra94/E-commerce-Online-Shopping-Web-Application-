package Pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;


public class LoginPage {
private WebDriver driver;
private By username = By.id("loginusername");
private By password = By.id("loginpassword");
private By loginSubmit = By.xpath("//button[text()='Log in']");


public LoginPage(WebDriver driver) { this.driver = driver; }


public void enterUsername(String user) { driver.findElement(username).sendKeys(user); }
public void enterPassword(String pass) { driver.findElement(password).sendKeys(pass); }
public void submit() { driver.findElement(loginSubmit).click(); }
}
