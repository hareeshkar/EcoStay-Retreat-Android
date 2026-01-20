package com.example.ecostayretreat.model;

/**
 * User model representing a guest in the hotel booking system.
 * Contains all professional fields expected in a real hospitality application.
 */
public class User {
    private int id;
    private String fullName;
    private String email;
    private String password;
    private String phoneNumber;
    private String birthdate;        // Format: YYYY-MM-DD
    private String nationality;
    private String address;
    private String profilePictureUri; // Local file path or content URI

    // Constructor for creating a new user during registration
    public User(String fullName, String email, String password, String phoneNumber, String birthdate) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.phoneNumber = phoneNumber;
        this.birthdate = birthdate;
    }

    // Full constructor for reading a user from the database
    public User(int id, String fullName, String email, String password, 
                String phoneNumber, String birthdate, String nationality, 
                String address, String profilePictureUri) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.phoneNumber = phoneNumber;
        this.birthdate = birthdate;
        this.nationality = nationality;
        this.address = address;
        this.profilePictureUri = profilePictureUri;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBirthdate() {
        return birthdate;
    }

    public void setBirthdate(String birthdate) {
        this.birthdate = birthdate;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getProfilePictureUri() {
        return profilePictureUri;
    }

    public void setProfilePictureUri(String profilePictureUri) {
        this.profilePictureUri = profilePictureUri;
    }
}
