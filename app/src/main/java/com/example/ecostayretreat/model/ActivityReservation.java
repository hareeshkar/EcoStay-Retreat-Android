package com.example.ecostayretreat.model;

public class ActivityReservation {
    private int id;
    private int userId;
    private int serviceId;
    private String reservationDate;
    private String reservationTime;

    public ActivityReservation(int id, int userId, int serviceId, String reservationDate, String reservationTime) {
        this.id = id;
        this.userId = userId;
        this.serviceId = serviceId;
        this.reservationDate = reservationDate;
        this.reservationTime = reservationTime;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public String getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(String reservationDate) {
        this.reservationDate = reservationDate;
    }

    public String getReservationTime() {
        return reservationTime;
    }

    public void setReservationTime(String reservationTime) {
        this.reservationTime = reservationTime;
    }
}
