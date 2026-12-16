package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import com.demo.servlet.LogoutServlet;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class AuthServletTestNG {

    private AuthService authService;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_01: LoginServlet.doGet khi chưa đăng nhập forward tới login.jsp")
    public void testLoginDoGetWithoutSession() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        LoginServlet servlet = new LoginServlet(authService);
        servlet.doGet(req, resp);

        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_02: LoginServlet.doPost đăng nhập thành công tạo session và redirect /rooms")
    public void testLoginDoPostSuccess() throws Exception {
        User admin = new User(1, "admin", "admin@homestay.vn", "Admin123", "ADMIN", true);
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(admin);
        when(req.getSession(true)).thenReturn(session);

        LoginServlet servlet = new LoginServlet(authService);
        servlet.doPost(req, resp);

        verify(session).setAttribute("currentUser", admin);
        verify(resp).sendRedirect("/rooms");
    }

    @Test(groups = {"regression"}, description = "TC_NG_03: LoginServlet.doPost tài khoản bị khóa hiển thị error và forward login.jsp")
    public void testLoginDoPostLockedAccount() throws Exception {
        when(req.getParameter("username")).thenReturn("locked");
        when(req.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123"))
                .thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        LoginServlet servlet = new LoginServlet(authService);
        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tài khoản đã bị khóa");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_04: RegisterServlet.doPost thành công redirect /login?registered=true")
    public void testRegisterDoPostSuccess() throws Exception {
        User newUser = new User(4, "guest01", "guest01@homestay.vn", "Guest123", "USER", true);
        when(req.getParameter("username")).thenReturn("guest01");
        when(req.getParameter("email")).thenReturn("guest01@homestay.vn");
        when(req.getParameter("password")).thenReturn("Guest123");
        when(req.getParameter("confirmPassword")).thenReturn("Guest123");
        when(authService.register("guest01", "guest01@homestay.vn", "Guest123", "Guest123"))
                .thenReturn(newUser);

        RegisterServlet servlet = new RegisterServlet(authService);
        servlet.doPost(req, resp);

        verify(resp).sendRedirect("/login?registered=true");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_05: LogoutServlet.doGet hủy session và redirect /login")
    public void testLogoutDoGetInvalidatesSession() throws Exception {
        when(req.getSession(false)).thenReturn(session);

        LogoutServlet servlet = new LogoutServlet();
        servlet.doGet(req, resp);

        verify(session).invalidate();
        verify(resp).sendRedirect("/login");
    }
}
