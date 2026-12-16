package com.demo.junit;

import com.demo.model.Room;
import com.demo.repository.DataStore;
import com.demo.service.RoomService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RoomServiceTest {

    private RoomService roomService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        roomService = new RoomService();
    }

    @Test
    @DisplayName("TC_JU_06: Tạo phòng mới hợp lệ (chuẩn hóa mã in hoa và biên capacity = 0)")
    void testCreateRoomSuccess() {
        Room room = roomService.create(" rm-010 ", "Cabin Đồi Thông", 750_000, 0, "Cabin");
        assertNotNull(room);
        assertTrue(room.getId() > 0);
        assertEquals("RM-010", room.getCode());
        assertEquals("Cabin Đồi Thông", room.getName());
        assertEquals(0, room.getCapacity());
    }

    @Test
    @DisplayName("TC_JU_07: Tạo phòng thất bại khi trùng mã hoặc vượt biên giá/sức chứa")
    void testCreateRoomInvalidInputs() {
        // Trùng mã phòng (không phân biệt hoa/thường)
        assertThrows(IllegalArgumentException.class, () ->
                roomService.create("rm-001", "Phòng Trùng Mã", 500_000, 2, "Standard"));

        // Giá phòng <= 0
        assertThrows(IllegalArgumentException.class, () ->
                roomService.create("RM-011", "Phòng Giá 0", 0, 2, "Standard"));

        // Giá phòng > 50.000.000
        assertThrows(IllegalArgumentException.class, () ->
                roomService.create("RM-012", "Phòng Quá Đắt", 50_000_001, 2, "Villa"));

        // Sức chứa > 20
        assertThrows(IllegalArgumentException.class, () ->
                roomService.create("RM-013", "Phòng Quá Đông", 500_000, 21, "Dorm"));
    }

    @Test
    @DisplayName("TC_JU_08: Cập nhật và xóa phòng hợp lệ, ném lỗi khi ID không tồn tại")
    void testUpdateAndDeleteRoom() {
        // Cập nhật phòng ID = 1 giữ nguyên mã RM-001
        Room updated = roomService.update(1, "RM-001", "Phòng Đôi Đã Sửa", 500_000, 3, "Deluxe");
        assertEquals("Phòng Đôi Đã Sửa", updated.getName());
        assertEquals(500_000, updated.getNightlyRate());

        // Cập nhật ID không tồn tại
        assertThrows(IllegalArgumentException.class, () ->
                roomService.update(999, "RM-999", "Không tồn tại", 500_000, 2, "Standard"));

        // Xóa phòng ID = 1
        roomService.delete(1);
        assertNull(roomService.findById(1));

        // Xóa ID không tồn tại
        assertThrows(IllegalArgumentException.class, () -> roomService.delete(999));
    }

    @Test
    @DisplayName("TC_JU_09: Tìm kiếm phòng theo từ khóa không phân biệt hoa/thường và từ khóa rỗng")
    void testSearchRoom() {
        // Từ khóa rỗng trả về toàn bộ 5 phòng mẫu
        assertEquals(5, roomService.search("").size());
        assertEquals(5, roomService.search(null).size());

        // Tìm theo loại phòng không phân biệt hoa/thường
        List<Room> villaRooms = roomService.search("villa");
        assertEquals(1, villaRooms.size());
        assertEquals("RM-003", villaRooms.get(0).getCode());
    }
}
