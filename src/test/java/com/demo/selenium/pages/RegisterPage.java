package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class RegisterPage {
    private final WebDriver driver;
    private final String baseUrl;

    private final By usernameInput = By.id("username");
    private final By emailInput = By.id("email");
    private final By passwordInput = By.id("password");
    private final By confirmPasswordInput = By.id("confirmPassword");
    private final By registerButton = By.id("btn-register");
    private final By errorMsg = By.id("error-msg");

    public RegisterPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
    }

    public void open() {
        driver.get(baseUrl + "/register");
    }

    public void register(String username, String email, String password, String confirmPassword) {
        driver.findElement(usernameInput).clear();
        driver.findElement(usernameInput).sendKeys(username);
        driver.findElement(emailInput).clear();
        driver.findElement(emailInput).sendKeys(email);
        driver.findElement(passwordInput).clear();
        driver.findElement(passwordInput).sendKeys(password);
        driver.findElement(confirmPasswordInput).clear();
        driver.findElement(confirmPasswordInput).sendKeys(confirmPassword);
        driver.findElement(registerButton).click();
    }

    public String getErrorMessage() {
        List<WebElement> els = driver.findElements(errorMsg);
        return els.isEmpty() ? "" : els.get(0).getText().trim();
    }
}
