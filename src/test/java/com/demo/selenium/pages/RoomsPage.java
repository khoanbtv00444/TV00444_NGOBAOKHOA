package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class RoomsPage {
    private final WebDriver driver;

    private final By welcomeUser = By.id("welcome-user");
    private final By codeInput = By.id("code");
    private final By nameInput = By.id("name");
    private final By nightlyRateInput = By.id("nightlyRate");
    private final By capacityInput = By.id("capacity");
    private final By typeInput = By.id("type");
    private final By saveButton = By.id("btn-save");
    private final By searchInput = By.id("search-input");
    private final By searchButton = By.id("btn-search");
    private final By successMsg = By.id("success-msg");
    private final By errorMsg = By.id("error-msg");
    private final By tableRows = By.cssSelector("#room-table tbody tr");

    public RoomsPage(WebDriver driver) {
        this.driver = driver;
    }

    public String getWelcomeText() {
        return driver.findElement(welcomeUser).getText().trim();
    }

    public void createRoom(String code, String name, String nightlyRate, String capacity, String type) {
        driver.findElement(codeInput).clear();
        driver.findElement(codeInput).sendKeys(code);
        driver.findElement(nameInput).clear();
        driver.findElement(nameInput).sendKeys(name);
        driver.findElement(nightlyRateInput).clear();
        driver.findElement(nightlyRateInput).sendKeys(nightlyRate);
        driver.findElement(capacityInput).clear();
        driver.findElement(capacityInput).sendKeys(capacity);
        driver.findElement(typeInput).clear();
        driver.findElement(typeInput).sendKeys(type);
        WebElement btn = driver.findElement(saveButton);
        btn.click();
        new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.stalenessOf(btn));
    }

    public void clickEditByRoomCode(String code) {
        WebElement row = driver.findElement(By.cssSelector("tr[data-room-code='" + code + "']"));
        row.findElement(By.cssSelector("button.btn-edit")).click();
    }

    public void updateNameAndSave(String newName) {
        driver.findElement(nameInput).clear();
        driver.findElement(nameInput).sendKeys(newName);
        WebElement btn = driver.findElement(saveButton);
        btn.click();
        new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.stalenessOf(btn));
    }

    public void clickDeleteByRoomCode(String code) {
        WebElement row = driver.findElement(By.cssSelector("tr[data-room-code='" + code + "']"));
        row.findElement(By.cssSelector("button.btn-danger")).click();
        new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.stalenessOf(row));
    }

    public void search(String keyword) {
        driver.findElement(searchInput).clear();
        driver.findElement(searchInput).sendKeys(keyword);
        WebElement btn = driver.findElement(searchButton);
        btn.click();
        new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.stalenessOf(btn));
    }

    public boolean hasRoomWithCode(String code) {
        return !driver.findElements(By.cssSelector("tr[data-room-code='" + code + "']")).isEmpty();
    }

    public String getRowTextByCode(String code) {
        List<WebElement> rows = driver.findElements(By.cssSelector("tr[data-room-code='" + code + "']"));
        return rows.isEmpty() ? "" : rows.get(0).getText();
    }

    public int getRowCount() {
        return driver.findElements(tableRows).size();
    }

    public String getSuccessMessage() {
        List<WebElement> els = driver.findElements(successMsg);
        return els.isEmpty() ? "" : els.get(0).getText().trim();
    }

    public String getErrorMessage() {
        List<WebElement> els = driver.findElements(errorMsg);
        return els.isEmpty() ? "" : els.get(0).getText().trim();
    }
}
