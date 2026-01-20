package com.example.ecostayretreat.model;

public class Room {
    private int id;
    private String roomType;
    private String description;
    private double pricePerNight;
    private int availability; // 1 for available, 0 for booked
    private String imageUrl; // New field

    public Room(int id, String roomType, String description, double pricePerNight, int availability, String imageUrl) {
        this.id = id;
        this.roomType = roomType;
        this.description = description;
        this.pricePerNight = pricePerNight;
        this.availability = availability;
        this.imageUrl = imageUrl; // New field
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(double pricePerNight) {
        this.pricePerNight = pricePerNight;
    }

    public int getAvailability() {
        return availability;
    }

    public void setAvailability(int availability) {
        this.availability = availability;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
