package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import com.demo.selenium.pages.RoomsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

public class AuthSeleniumTest extends BaseSeleniumSetup {

    @Test
    @DisplayName("TC_SE_01: Đăng ký tài khoản mới thành công trên giao diện")
    void testRegisterSuccess() {
        String suffix = uniqueSuffix();
        String username = "user_" + suffix;
        String email = "user_" + suffix + "@homestay.vn";

        RegisterPage registerPage = new RegisterPage(driver, BASE_URL);
        registerPage.open();
        registerPage.register(username, email, "Pass123", "Pass123");

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.urlContains("/login?registered=true"));

        LoginPage loginPage = new LoginPage(driver, BASE_URL);
        assertTrue(driver.getCurrentUrl().contains("/login?registered=true"));
        assertTrue(loginPage.getSuccessMessage().contains("Đăng ký tài khoản thành công"));
        logPassWithScreenshot("TC_SE_01_register_success", "Đăng ký thành công tài khoản " + username);
    }

    @Test
    @DisplayName("TC_SE_02: Đăng ký thất bại khi mật khẩu xác nhận không khớp")
    void testRegisterConfirmPasswordMismatch() {
        String suffix = uniqueSuffix();
        RegisterPage registerPage = new RegisterPage(driver, BASE_URL);
        registerPage.open();
        registerPage.register("bad_" + suffix, "bad_" + suffix + "@homestay.vn", "Pass123", "Pass999");

        assertTrue(driver.getCurrentUrl().contains("/register"));
        assertTrue(registerPage.getErrorMessage().contains("Xác nhận mật khẩu không khớp"));
        logPassWithScreenshot("TC_SE_02_register_mismatch", "Hiển thị lỗi khi xác nhận mật khẩu không khớp");
    }

    @Test
    @DisplayName("TC_SE_03: Đăng nhập thành công với tài khoản admin")
    void testLoginSuccess() {
        LoginPage loginPage = new LoginPage(driver, BASE_URL);
        loginPage.open();
        loginPage.login("admin", "Admin123");

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.urlContains("/rooms"));

        RoomsPage roomsPage = new RoomsPage(driver);
        assertTrue(driver.getCurrentUrl().contains("/rooms"));
        assertTrue(roomsPage.getWelcomeText().contains("admin"));
        logPassWithScreenshot("TC_SE_03_login_success", "Đăng nhập thành công và chuyển tới /rooms");
    }

    @Test
    @DisplayName("TC_SE_04: Đăng nhập thất bại với tài khoản bị khóa")
    void testLoginLockedUser() {
        LoginPage loginPage = new LoginPage(driver, BASE_URL);
        loginPage.open();
        loginPage.login("locked", "Locked123");

        assertTrue(driver.getCurrentUrl().contains("/login"));
        assertTrue(loginPage.getErrorMessage().contains("Tài khoản đã bị khóa"));
        logPassWithScreenshot("TC_SE_04_login_locked", "Hiển thị lỗi tài khoản bị khóa");
    }
}
