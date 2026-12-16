package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RoomsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RoomSeleniumTest extends BaseSeleniumSetup {

    private RoomsPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver, BASE_URL);
        loginPage.open();
        loginPage.login("admin", "Admin123");
        return new RoomsPage(driver);
    }

    @Test
    @DisplayName("TC_SE_05: Thêm phòng mới thành công trên trang quản lý phòng")
    void testCreateRoomSuccess() {
        RoomsPage roomsPage = loginAsAdmin();
        String code = "RM-" + uniqueSuffix();

        roomsPage.createRoom(code, "Cabin Gỗ Thông", "950000", "4", "Cabin");

        assertTrue(roomsPage.getSuccessMessage().contains("Thêm phòng mới thành công"));
        assertTrue(roomsPage.hasRoomWithCode(code));
        logPassWithScreenshot("TC_SE_05_create_room", "Thêm phòng mới " + code + " thành công");
    }

    @Test
    @DisplayName("TC_SE_06: Tìm kiếm phòng theo từ khóa trên trang quản lý phòng")
    void testSearchRoom() {
        RoomsPage roomsPage = loginAsAdmin();

        roomsPage.search("Villa");

        assertTrue(roomsPage.getRowCount() >= 1);
        assertTrue(roomsPage.hasRoomWithCode("RM-003"));
        logPassWithScreenshot("TC_SE_06_search_room", "Tìm kiếm phòng với từ khóa 'Villa' thành công");
    }

    @Test
    @DisplayName("TC_SE_07: Sửa thông tin phòng đã tạo phải cập nhật đúng bản ghi (Phát hiện Bug #3)")
    void testEditRoomMustUpdateExistingRecord() {
        RoomsPage roomsPage = loginAsAdmin();
        String code = "RM-" + uniqueSuffix();

        // Tạo phòng mới trước
        roomsPage.createRoom(code, "Phòng Trước Khi Sửa", "700000", "2", "Deluxe");
        assertTrue(roomsPage.hasRoomWithCode(code));

        // Bấm nút Sửa và đổi tên phòng (giữ nguyên mã phòng)
        roomsPage.clickEditByRoomCode(code);
        roomsPage.updateNameAndSave("Phòng Sau Khi Sửa");

        String success = roomsPage.getSuccessMessage();
        if (!success.contains("Cập nhật phòng thành công")) {
            logFailWithScreenshot("TC_SE_07_edit_room_bug",
                    "Bug #3: Sửa phòng không cập nhật được. Error hiển thị: " + roomsPage.getErrorMessage());
        } else {
            logPassWithScreenshot("TC_SE_07_edit_room_pass", "Cập nhật phòng thành công");
        }

        // Theo BR-ROOM-07: phải cập nhật đúng bản ghi cũ và hiển thị thông báo thành công
        assertTrue(success.contains("Cập nhật phòng thành công"),
                "Theo BR-ROOM-07 phải cập nhật bản ghi hiện tại, nhưng thực tế gặp lỗi: " + roomsPage.getErrorMessage());
        assertTrue(roomsPage.getRowTextByCode(code).contains("Phòng Sau Khi Sửa"));
    }

    @Test
    @DisplayName("TC_SE_08: Xóa phòng đã tạo thành công trên trang quản lý phòng")
    void testDeleteRoomSuccess() {
        RoomsPage roomsPage = loginAsAdmin();
        String code = "RM-" + uniqueSuffix();

        roomsPage.createRoom(code, "Phòng Chờ Xóa", "500000", "2", "Standard");
        assertTrue(roomsPage.hasRoomWithCode(code));

        roomsPage.clickDeleteByRoomCode(code);

        assertTrue(roomsPage.getSuccessMessage().contains("Đã xóa phòng thành công"));
        assertFalse(roomsPage.hasRoomWithCode(code));
        logPassWithScreenshot("TC_SE_08_delete_room", "Xóa phòng " + code + " thành công");
    }
}
