package Pages;



import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;


import java.util.List;


public class HomePage {
private WebDriver driver;
private By loginBtn = By.id("login2");
private By signUpBtn = By.id("signin2");
private By categories = By.cssSelector(".list-group a");
private By productTitles = By.cssSelector(".card-title a");


public HomePage(WebDriver driver) {
this.driver = driver;
}


public void clickLogin() { driver.findElement(loginBtn).click(); }
public void clickSignUp() { driver.findElement(signUpBtn).click(); }


public void clickCategory(String catName) {
List<WebElement> cats = driver.findElements(categories);
for (WebElement c : cats) {
if (c.getText().trim().equalsIgnoreCase(catName)) { c.click(); break; }
}
}


public void openProduct(String productName) {
List<WebElement> prods = driver.findElements(productTitles);
for (WebElement p : prods) {
if (p.getText().trim().equalsIgnoreCase(productName)) { p.click(); break; }
}
}
}
