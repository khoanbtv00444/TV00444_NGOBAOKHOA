package com.demo.testng;

import com.demo.model.Room;
import com.demo.model.User;
import com.demo.service.RoomService;
import com.demo.servlet.RoomServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.Mockito.*;

public class RoomServletTestNG {

    private RoomService roomService;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        roomService = mock(RoomService.class);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_06: RoomServlet.doGet khi chưa đăng nhập redirect /login")
    public void testRoomDoGetUnauthenticated() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        RoomServlet servlet = new RoomServlet(roomService);
        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/login");
        verifyNoInteractions(roomService);
    }

    @Test(groups = {"regression"}, description = "TC_NG_07: RoomServlet.doGet khi đã đăng nhập hiển thị danh sách phòng")
    public void testRoomDoGetAuthenticated() throws Exception {
        User admin = new User(1, "admin", "admin@homestay.vn", "Admin123", "ADMIN", true);
        List<Room> rooms = List.of(new Room(1, "RM-001", "Phòng Đôi", 450_000, 2, "Standard"));

        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(admin);
        when(req.getParameter("keyword")).thenReturn(null);
        when(roomService.findAll()).thenReturn(rooms);
        when(req.getRequestDispatcher("/WEB-INF/views/rooms.jsp")).thenReturn(dispatcher);

        RoomServlet servlet = new RoomServlet(roomService);
        servlet.doGet(req, resp);

        verify(req).setAttribute("rooms", rooms);
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_08: RoomServlet.doPost khi chưa đăng nhập phải redirect /login và không xóa dữ liệu (Phát hiện Bug #2)")
    public void testRoomDoPostUnauthenticatedMustRedirect() throws Exception {
        // BR-ROOM-01: Mọi thao tác POST trên /rooms bắt buộc kiểm tra đăng nhập
        when(req.getSession(false)).thenReturn(null);
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("1");
        when(req.getRequestDispatcher("/WEB-INF/views/rooms.jsp")).thenReturn(dispatcher);

        RoomServlet servlet = new RoomServlet(roomService);
        servlet.doPost(req, resp);

        verify(resp).sendRedirect("/login");
        verifyNoInteractions(roomService);
    }
}
