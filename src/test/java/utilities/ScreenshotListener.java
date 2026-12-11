package utilities;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScreenshotListener implements ITestListener {

    private static final String SCREENSHOT_DIR = "Screenshots";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    @Override
    public void onTestSuccess(ITestResult result) {
        captureScreenshot(result, "PASSED");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        captureScreenshot(result, "FAILED");
    }

    private void captureScreenshot(ITestResult result, String status) {
        WebDriver driver = extractDriver(result);
        if (driver == null) {
            return;
        }

        try {
            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path targetDir = Paths.get(SCREENSHOT_DIR);
            Files.createDirectories(targetDir);

            String timestamp = LocalDateTime.now().format(FORMATTER);
            String fileName = result.getName() + "_" + status + "_" + timestamp + ".png";
            Path destination = targetDir.resolve(fileName);

            Files.copy(srcFile.toPath(), destination);
            System.out.println("Screenshot saxlanıldı (" + status + "): " + destination.toAbsolutePath());
        } catch (IOException | ClassCastException e) {
            System.out.println("Screenshot çəkilərkən xəta baş verdi: " + e.getMessage());
        }
    }

    private WebDriver extractDriver(ITestResult result) {
        Object testInstance = result.getInstance();
        Class<?> currentClass = testInstance.getClass();

        while (currentClass != null) {
            for (Field field : currentClass.getDeclaredFields()) {
                if (WebDriver.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    try {
                        Object value = field.get(testInstance);
                        if (value instanceof WebDriver) {
                            return (WebDriver) value;
                        }
                    } catch (IllegalAccessException ignored) {
                    }
                }
            }
            currentClass = currentClass.getSuperclass();
        }
        return null;
    }
}