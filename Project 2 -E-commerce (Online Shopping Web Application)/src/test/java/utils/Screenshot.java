package utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Screenshot {

    public static String takeScreenshot(WebDriver driver, String namePrefix) {
        try {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
            String fileName = namePrefix + "_" + timestamp + ".png";
            Path screenshotsDir = Path.of(System.getProperty("user.dir"), "test-output", "screenshots");
            Files.createDirectories(screenshotsDir);

            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dst = screenshotsDir.resolve(fileName);
            Files.copy(src.toPath(), dst);

            // Return path relative to project root for Extent to pick up
            return dst.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to take screenshot: " + e.getMessage(), e);
        }
    }
}
