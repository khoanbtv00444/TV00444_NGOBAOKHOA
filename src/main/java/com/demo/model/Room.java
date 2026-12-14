package com.demo.model;

public class Room {
    private int id;
    private String code;
    private String name;
    private double nightlyRate;
    private int capacity;
    private String type;

    public Room() {
    }

    public Room(int id, String code, String name, double nightlyRate, int capacity, String type) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.nightlyRate = nightlyRate;
        this.capacity = capacity;
        this.type = type;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getNightlyRate() {
        return nightlyRate;
    }

    public void setNightlyRate(double nightlyRate) {
        this.nightlyRate = nightlyRate;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
