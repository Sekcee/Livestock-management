package com.example.livestock;

public class UserModel {

    private String userId;
    private String name;
    private String lastname;
    private String email;
    private String phone;
    private String type;
    private String status;

    // Empty constructor (required sometimes)
    public UserModel() {
    }

    // Full constructor
    public UserModel(String userId, String name, String lastname,
                     String email, String phone, String type, String status) {
        this.userId = userId;
        this.name = name;
        this.lastname = lastname;
        this.email = email;
        this.phone = phone;
        this.type = type;
        this.status = status;
    }

    // Getters
    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getLastname() {
        return lastname;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }

    // Setters
    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
