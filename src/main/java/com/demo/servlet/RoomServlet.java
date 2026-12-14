package com.demo.servlet;

import com.demo.model.Room;
import com.demo.service.RoomService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

public class RoomServlet extends HttpServlet {
    private final RoomService roomService;

    public RoomServlet() {
        this(new RoomService());
    }

    public RoomServlet(RoomService roomService) {
        this.roomService = roomService;
    }

    private boolean isAuthenticated(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && session.getAttribute("currentUser") != null;
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAuthenticated(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        String keyword = req.getParameter("keyword");
        List<Room> rooms = (keyword == null || keyword.trim().isEmpty())
                ? roomService.findAll()
                : roomService.search(keyword);
        req.setAttribute("rooms", rooms);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/rooms.jsp").forward(req, resp);
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Seeded Bug #2: Thiếu kiểm tra isAuthenticated(req) trong doPost()
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");
        try {
            if ("delete".equalsIgnoreCase(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                roomService.delete(id);
                req.setAttribute("success", "Đã xóa phòng thành công");
            } else {
                String idParam = req.getParameter("id");
                String code = req.getParameter("code");
                String name = req.getParameter("name");
                String type = req.getParameter("type");

                double nightlyRate;
                int capacity;
                try {
                    nightlyRate = Double.parseDouble(req.getParameter("nightlyRate"));
                    capacity = Integer.parseInt(req.getParameter("capacity"));
                } catch (NumberFormatException | NullPointerException e) {
                    throw new IllegalArgumentException("Giá phòng và sức chứa phải là số hợp lệ");
                }

                if (idParam == null || idParam.trim().isEmpty()) {
                    roomService.create(code, name, nightlyRate, capacity, type);
                    req.setAttribute("success", "Thêm phòng mới thành công");
                } else {
                    int id = Integer.parseInt(idParam.trim());
                    roomService.update(id, code, name, nightlyRate, capacity, type);
                    req.setAttribute("success", "Cập nhật phòng thành công");
                }
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        }

        req.setAttribute("rooms", roomService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/rooms.jsp").forward(req, resp);
    }
}
