package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01: Đăng nhập thành công với tài khoản hợp lệ")
    void testLoginSuccess() {
        User user = authService.login("admin", "Admin123");
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isActive());
    }

    @Test
    @DisplayName("TC_JU_02: Đăng nhập thất bại khi sai mật khẩu hoặc bỏ trống")
    void testLoginInvalidCredentials() {
        assertNull(authService.login("admin", "WrongPass1"));
        assertNull(authService.login("notexist", "Admin123"));
        assertNull(authService.login("", "Admin123"));
        assertNull(authService.login("admin", ""));
        assertNull(authService.login(null, "Admin123"));
    }

    @Test
    @DisplayName("TC_JU_03: Đăng nhập tài khoản bị khóa ném IllegalStateException")
    void testLoginLockedAccount() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("locked", "Locked123")
        );
        assertEquals("Tài khoản đã bị khóa", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_04: Kiểm tra quy tắc mật khẩu hợp lệ và giá trị biên")
    void testIsValidPassword() {
        // Hợp lệ: biên 6 ký tự, có chữ và số
        assertTrue(authService.isValidPassword("Abc123"));
        // Hợp lệ: biên 32 ký tự
        assertTrue(authService.isValidPassword("Abcdefghij1234567890abcdefghij12"));
        // Không hợp lệ: 5 ký tự (dưới biên)
        assertFalse(authService.isValidPassword("Abc12"));
        // Không hợp lệ: chứa khoảng trắng
        assertFalse(authService.isValidPassword("Abc 123"));
        // Không hợp lệ: chỉ có chữ, thiếu số
        assertFalse(authService.isValidPassword("Abcdef"));
        // Không hợp lệ: null
        assertFalse(authService.isValidPassword(null));
    }

    @Test
    @DisplayName("TC_JU_05: Đăng ký tài khoản thành công và từ chối dữ liệu không hợp lệ")
    void testRegisterSuccessAndValidation() {
        User created = authService.register("newuser01", "newuser01@homestay.vn", "Pass123", "Pass123");
        assertNotNull(created);
        assertEquals("newuser01", created.getUsername());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());

        // Trùng username
        assertThrows(IllegalArgumentException.class, () ->
                authService.register("newuser01", "other@homestay.vn", "Pass123", "Pass123"));

        // Mật khẩu xác nhận không khớp
        assertThrows(IllegalArgumentException.class, () ->
                authService.register("newuser02", "newuser02@homestay.vn", "Pass123", "Pass456"));
    }
}
