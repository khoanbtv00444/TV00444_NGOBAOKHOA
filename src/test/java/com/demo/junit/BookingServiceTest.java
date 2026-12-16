package com.demo.junit;

import com.demo.repository.DataStore;
import com.demo.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BookingServiceTest {

    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        bookingService = new BookingService();
    }

    @Test
    @DisplayName("TC_JU_10: Tính hóa đơn không giảm giá (1-2 đêm) và kiểm tra đầu vào không hợp lệ")
    void testCalculateBillBasicAndInvalidInputs() {
        // 2 đêm không mã ưu đãi -> giảm 0%
        assertEquals(1_000_000, bookingService.calculateBill(500_000, 2, null));

        // Giá <= 0 -> IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> bookingService.calculateBill(0, 2, null));

        // Số đêm <= 0 hoặc > 30 -> IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> bookingService.calculateBill(500_000, 0, null));
        assertThrows(IllegalArgumentException.class, () -> bookingService.calculateBill(500_000, 31, null));
    }

    @Test
    @DisplayName("TC_JU_11: Tính hóa đơn giảm giá theo số đêm (3-6 đêm giảm 10%, 7-30 đêm giảm 15%)")
    void testCalculateBillStayDiscounts() {
        // 3 đêm: 500_000 * 3 = 1_500_000, giảm 10% -> 1_350_000
        assertEquals(1_350_000, bookingService.calculateBill(500_000, 3, ""));

        // 7 đêm: 1_000_000 * 7 = 7_000_000, giảm 15% -> 5_950_000
        assertEquals(5_950_000, bookingService.calculateBill(1_000_000, 7, null));
    }

    @Test
    @DisplayName("TC_JU_12: Tính hóa đơn với mã VIPSTAY (giảm 25%, trần tối đa 1.000.000 VNĐ)")
    void testCalculateBillVipStay() {
        // 2 đêm x 500_000 = 1_000_000, giảm VIPSTAY 25% (250_000) -> 750_000
        assertEquals(750_000, bookingService.calculateBill(500_000, 2, "VIPSTAY"));

        // 7 đêm x 1_000_000 = 7_000_000 -> afterStay = 5_950_000
        // 25% của 5_950_000 = 1_487_500 > trần 1_000_000 -> giảm tối đa 1_000_000 -> 4_950_000
        assertEquals(4_950_000, bookingService.calculateBill(1_000_000, 7, "vipstay"));
    }

    @Test
    @DisplayName("TC_JU_13: Tính hóa đơn mã LOWSEASON đủ điều kiện (afterStay >= 1.500.000) và mã mùa sai")
    void testCalculateBillLowSeasonEligibleAndInvalidCode() {
        // 2 đêm x 1_000_000 = 2_000_000 -> afterStay = 2_000_000 >= 1_500_000
        // giảm 15% = 300_000 -> 1_700_000
        assertEquals(1_700_000, bookingService.calculateBill(1_000_000, 2, "LOWSEASON"));

        // Mã mùa không hợp lệ -> IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () ->
                bookingService.calculateBill(1_000_000, 2, "SUMMER2026"));
    }

    @Test
    @DisplayName("TC_JU_14: Mã LOWSEASON khi subtotal >= 1.500.000 nhưng afterStay < 1.500.000 không được giảm (Phát hiện Bug #1)")
    void testCalculateBillLowSeasonThresholdUsesAfterStay() {
        // BR-BOOK-03: subtotal = 500_000 * 3 = 1_500_000; sau giảm 10% (3 đêm) -> afterStay = 1_350_000 (< 1_500_000)
        // Theo đặc tả, KHÔNG được giảm thêm mã LOWSEASON -> tổng phải là 1_350_000
        double actual = bookingService.calculateBill(500_000, 3, "LOWSEASON");
        assertEquals(1_350_000, actual,
                "Theo BR-BOOK-03, điều kiện LOWSEASON phải kiểm tra trên afterStay (1.350.000 < 1.500.000) nên không giảm thêm");
    }
}
