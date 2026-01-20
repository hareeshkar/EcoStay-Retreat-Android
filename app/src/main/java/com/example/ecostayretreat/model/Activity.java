package com.example.ecostayretreat.model;

public class Activity {
    private int id;
    private String serviceName;
    private String description;
    private String imageUrl; // New field

    public Activity(int id, String serviceName, String description, String imageUrl) {
        this.id = id;
        this.serviceName = serviceName;
        this.description = description;
        this.imageUrl = imageUrl; // New field
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl; // New getter
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl; // New setter
    }
}
