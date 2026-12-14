package com.demo.service;

import com.demo.repository.DataStore;

public class BookingService {
    public static final int MAX_NIGHTS = 30;
    public static final double MIN_AFTER_STAY_FOR_LOWSEASON = 1_500_000;
    public static final double MAX_LOWSEASON_DISCOUNT = 500_000;
    public static final double MAX_VIPSTAY_DISCOUNT = 1_000_000;

    @SuppressWarnings("unused")
    private final DataStore dataStore;

    public BookingService() {
        this(DataStore.getInstance());
    }

    public BookingService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public double calculateBill(double nightlyRate, int nights, String seasonCode) {
        if (nightlyRate <= 0) {
            throw new IllegalArgumentException("Giá phòng mỗi đêm phải lớn hơn 0");
        }
        if (nights <= 0 || nights > MAX_NIGHTS) {
            throw new IllegalArgumentException("Số đêm lưu trú phải từ 1 đến 30 đêm");
        }

        double subtotal = nightlyRate * nights;
        double stayDiscountRate;
        if (nights >= 7) {
            stayDiscountRate = 0.15;
        } else if (nights >= 3) {
            stayDiscountRate = 0.10;
        } else {
            stayDiscountRate = 0.0;
        }

        double afterStay = subtotal * (1.0 - stayDiscountRate);
        double seasonDiscount = 0.0;

        if (seasonCode != null && !seasonCode.trim().isEmpty()) {
            String code = seasonCode.trim().toUpperCase();
            switch (code) {
                case "LOWSEASON":
                    // Seeded Bug #1: Kiểm tra ngưỡng trên subtotal thay vì afterStay
                    if (subtotal >= MIN_AFTER_STAY_FOR_LOWSEASON) {
                        seasonDiscount = Math.min(afterStay * 0.15, MAX_LOWSEASON_DISCOUNT);
                    }
                    break;
                case "VIPSTAY":
                    seasonDiscount = Math.min(afterStay * 0.25, MAX_VIPSTAY_DISCOUNT);
                    break;
                default:
                    throw new IllegalArgumentException("Mã ưu đãi mùa không hợp lệ: " + seasonCode);
            }
        }

        return Math.round(Math.max(0.0, afterStay - seasonDiscount));
    }
}
