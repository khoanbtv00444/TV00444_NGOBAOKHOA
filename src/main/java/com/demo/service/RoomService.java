package com.demo.service;

import com.demo.model.Room;
import com.demo.repository.DataStore;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class RoomService {
    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z0-9-]{3,15}$");
    public static final double MAX_NIGHTLY_RATE = 50_000_000;
    public static final int MAX_CAPACITY = 20;

    private final DataStore dataStore;

    public RoomService() {
        this(DataStore.getInstance());
    }

    public RoomService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public List<Room> findAll() {
        return dataStore.findAllRooms();
    }

    public List<Room> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String kw = keyword.trim().toLowerCase();
        List<Room> result = new ArrayList<>();
        for (Room r : dataStore.findAllRooms()) {
            if (r.getCode().toLowerCase().contains(kw)
                    || r.getName().toLowerCase().contains(kw)
                    || r.getType().toLowerCase().contains(kw)) {
                result.add(r);
            }
        }
        return result;
    }

    public Room findById(int id) {
        return dataStore.findRoomById(id);
    }

    public Room create(String code, String name, double nightlyRate, int capacity, String type) {
        String normalizedCode = normalizeAndValidateCode(code, null);
        String trimmedName = validateName(name);
        validateNightlyRate(nightlyRate);
        validateCapacity(capacity);
        String trimmedType = validateType(type);

        Room room = new Room(0, normalizedCode, trimmedName, nightlyRate, capacity, trimmedType);
        return dataStore.saveRoom(room);
    }

    public Room update(int id, String code, String name, double nightlyRate, int capacity, String type) {
        Room existing = dataStore.findRoomById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy phòng với ID: " + id);
        }
        String normalizedCode = normalizeAndValidateCode(code, id);
        String trimmedName = validateName(name);
        validateNightlyRate(nightlyRate);
        validateCapacity(capacity);
        String trimmedType = validateType(type);

        existing.setCode(normalizedCode);
        existing.setName(trimmedName);
        existing.setNightlyRate(nightlyRate);
        existing.setCapacity(capacity);
        existing.setType(trimmedType);
        return dataStore.saveRoom(existing);
    }

    public void delete(int id) {
        if (!dataStore.deleteRoom(id)) {
            throw new IllegalArgumentException("Không tìm thấy phòng để xóa với ID: " + id);
        }
    }

    private String normalizeAndValidateCode(String code, Integer currentId) {
        String normalized = code == null ? "" : code.trim().toUpperCase();
        if (!CODE_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Mã phòng phải từ 3–15 ký tự (chữ in hoa, số, dấu gạch ngang)");
        }
        Room duplicate = dataStore.findRoomByCode(normalized);
        if (duplicate != null && (currentId == null || duplicate.getId() != currentId)) {
            throw new IllegalArgumentException("Mã phòng đã tồn tại: " + normalized);
        }
        return normalized;
    }

    private String validateName(String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.length() < 2 || trimmed.length() > 100) {
            throw new IllegalArgumentException("Tên phòng phải từ 2–100 ký tự");
        }
        return trimmed;
    }

    private void validateNightlyRate(double nightlyRate) {
        if (nightlyRate <= 0 || nightlyRate > MAX_NIGHTLY_RATE) {
            throw new IllegalArgumentException("Giá phòng mỗi đêm phải > 0 và <= 50.000.000 VNĐ");
        }
    }

    private void validateCapacity(int capacity) {
        if (capacity < 0 || capacity > MAX_CAPACITY) {
            throw new IllegalArgumentException("Sức chứa phải từ 0 đến 20 khách");
        }
    }

    private String validateType(String type) {
        String trimmed = type == null ? "" : type.trim();
        if (trimmed.length() < 2 || trimmed.length() > 40) {
            throw new IllegalArgumentException("Loại phòng phải từ 2–40 ký tự");
        }
        return trimmed;
    }
}
