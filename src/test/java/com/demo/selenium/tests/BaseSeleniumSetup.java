package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.demo.AppServer;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.IOException;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

public abstract class BaseSeleniumSetup {

    protected static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:8080");
    protected static Tomcat embeddedTomcat;
    protected static ExtentReports extent;

    protected WebDriver driver;
    protected ExtentTest testReport;

    @BeforeAll
    static void initSuite() throws Exception {
        if (!isPortOpen("localhost", 8080)) {
            embeddedTomcat = AppServer.createAndStart(8080);
        }
        if (extent == null) {
            Path reportDir = Path.of("target", "extent-reports");
            Files.createDirectories(reportDir);
            ExtentSparkReporter spark = new ExtentSparkReporter(reportDir.resolve("selenium-report.html").toString());
            spark.config().setDocumentTitle("SOF309 Selenium Test Report");
            spark.config().setReportName("Homestay Booking Mini - E2E UI Tests");
            extent = new ExtentReports();
            extent.attachReporter(spark);
        }
    }

    @AfterAll
    static void tearDownSuite() throws Exception {
        if (extent != null) {
            extent.flush();
        }
        if (embeddedTomcat != null) {
            embeddedTomcat.stop();
            embeddedTomcat.destroy();
            embeddedTomcat = null;
        }
    }

    @BeforeEach
    void startBrowser(TestInfo testInfo) {
        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1280,900");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        testReport = extent.createTest(testInfo.getDisplayName());
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    protected String takeScreenshot(String fileName) {
        try {
            Path screenshotDir = Path.of("target", "screenshots");
            Files.createDirectories(screenshotDir);
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dest = screenshotDir.resolve(fileName + ".png");
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            return dest.toAbsolutePath().toString();
        } catch (IOException e) {
            return null;
        }
    }

    protected void logPassWithScreenshot(String name, String message) {
        String path = takeScreenshot(name);
        if (path != null) {
            testReport.pass(message, MediaEntityBuilder.createScreenCaptureFromPath(path).build());
        } else {
            testReport.pass(message);
        }
    }

    protected void logFailWithScreenshot(String name, String message) {
        String path = takeScreenshot(name);
        if (path != null) {
            testReport.fail(message, MediaEntityBuilder.createScreenCaptureFromPath(path).build());
        } else {
            testReport.fail(message);
        }
    }

    protected String uniqueSuffix() {
        String ts = String.valueOf(System.currentTimeMillis());
        return ts.substring(ts.length() - 6);
    }

    private static boolean isPortOpen(String host, int port) {
        try (Socket ignored = new Socket(host, port)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
