<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <title>Quản lý Phòng Homestay — Homestay Booking Mini</title>
    <style>
        body { font-family: system-ui, sans-serif; background: #f8fafc; margin: 0; padding: 24px; color: #1e293b; }
        .container { max-width: 1040px; margin: 0 auto; }
        .topbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; background: #fff; padding: 14px 20px; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
        .panel { background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); margin-bottom: 20px; }
        .grid { display: grid; grid-template-columns: repeat(5, 1fr); gap: 12px; }
        label { display: block; font-size: 13px; font-weight: 600; margin-bottom: 4px; }
        input { width: 100%; padding: 8px; box-sizing: border-box; border: 1px solid #cbd5e1; border-radius: 4px; }
        .actions { margin-top: 14px; display: flex; gap: 8px; }
        button, .btn { padding: 8px 14px; border: none; border-radius: 4px; cursor: pointer; font-weight: 600; text-decoration: none; font-size: 14px; }
        .btn-primary { background: #2563eb; color: #fff; }
        .btn-secondary { background: #64748b; color: #fff; }
        .btn-danger { background: #dc2626; color: #fff; }
        .btn-edit { background: #f59e0b; color: #fff; }
        .alert-error { background: #fee2e2; color: #b91c1c; padding: 10px 14px; border-radius: 4px; margin-bottom: 14px; }
        .alert-success { background: #dcfce7; color: #15803d; padding: 10px 14px; border-radius: 4px; margin-bottom: 14px; }
        table { width: 100%; border-collapse: collapse; background: #fff; }
        th, td { padding: 10px 12px; border-bottom: 1px solid #e2e8f0; text-align: left; font-size: 14px; }
        th { background: #f1f5f9; }
        .search-bar { display: flex; gap: 8px; margin-bottom: 14px; }
        .search-bar input { max-width: 320px; }
    </style>
</head>
<body>
<div class="container">
    <div class="topbar">
        <div>
            <strong>Homestay Booking Mini</strong> —
            <span id="welcome-user">Xin chào, ${sessionScope.currentUser.username}</span>
        </div>
        <a id="btn-logout" class="btn btn-secondary" href="${pageContext.request.contextPath}/logout">Đăng xuất</a>
    </div>

    <c:if test="${not empty error}">
        <div id="error-msg" class="alert-error">${error}</div>
    </c:if>
    <c:if test="${not empty success}">
        <div id="success-msg" class="alert-success">${success}</div>
    </c:if>

    <div class="panel">
        <h2 style="margin-top:0;font-size:18px;">Thông tin Phòng Homestay</h2>
        <form id="room-form" method="post" action="${pageContext.request.contextPath}/rooms">
            <input type="hidden" name="action" value="save"/>
            <!-- Seeded Bug #3: đặt name="roomId" trong khi RoomServlet.doPost() đọc req.getParameter("id") -->
            <input type="hidden" id="room-id" name="roomId" value=""/>
            <div class="grid">
                <div>
                    <label for="code">Mã phòng</label>
                    <input id="code" name="code" type="text" placeholder="RM-006" required/>
                </div>
                <div>
                    <label for="name">Tên phòng</label>
                    <input id="name" name="name" type="text" placeholder="Cabin Rừng Thông" required/>
                </div>
                <div>
                    <label for="nightlyRate">Giá / đêm (VNĐ)</label>
                    <input id="nightlyRate" name="nightlyRate" type="number" step="any" required/>
                </div>
                <div>
                    <label for="capacity">Sức chứa</label>
                    <input id="capacity" name="capacity" type="number" required/>
                </div>
                <div>
                    <label for="type">Loại phòng</label>
                    <input id="type" name="type" type="text" placeholder="Deluxe" required/>
                </div>
            </div>
            <div class="actions">
                <button id="btn-save" type="submit" class="btn-primary">Lưu phòng</button>
                <button id="btn-reset" type="button" class="btn-secondary" onclick="resetRoomForm()">Làm mới</button>
            </div>
        </form>
    </div>

    <div class="panel">
        <form id="search-form" class="search-bar" method="get" action="${pageContext.request.contextPath}/rooms">
            <input id="search-input" name="keyword" type="text" value="${keyword}" placeholder="Tìm theo mã, tên phòng hoặc loại phòng..."/>
            <button id="btn-search" type="submit" class="btn-primary">Tìm kiếm</button>
        </form>

        <table id="room-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>Mã phòng</th>
                <th>Tên phòng</th>
                <th>Giá / đêm</th>
                <th>Sức chứa</th>
                <th>Loại phòng</th>
                <th>Thao tác</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="item" items="${rooms}">
                <tr data-room-code="${item.code}">
                    <td>${item.id}</td>
                    <td>${item.code}</td>
                    <td>${item.name}</td>
                    <td>${item.nightlyRate}</td>
                    <td>${item.capacity}</td>
                    <td>${item.type}</td>
                    <td style="display:flex;gap:6px;">
                        <button id="btn-edit-${item.id}" type="button" class="btn-edit"
                                onclick="editRoom('${item.id}', '${item.code}', '${item.name}', '${item.nightlyRate}', '${item.capacity}', '${item.type}')">
                            Sửa
                        </button>
                        <form method="post" action="${pageContext.request.contextPath}/rooms" style="margin:0;">
                            <input type="hidden" name="action" value="delete"/>
                            <input type="hidden" name="id" value="${item.id}"/>
                            <button id="btn-delete-${item.id}" type="submit" class="btn-danger">Xóa</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<script>
    function editRoom(id, code, name, nightlyRate, capacity, type) {
        document.getElementById('room-id').value = id;
        document.getElementById('code').value = code;
        document.getElementById('name').value = name;
        document.getElementById('nightlyRate').value = nightlyRate;
        document.getElementById('capacity').value = capacity;
        document.getElementById('type').value = type;
    }

    function resetRoomForm() {
        document.getElementById('room-id').value = '';
        document.getElementById('room-form').reset();
    }
</script>
</body>
</html>
