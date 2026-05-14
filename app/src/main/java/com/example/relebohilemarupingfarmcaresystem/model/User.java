package com.example.relebohilemarupingfarmcaresystem.model;

public class User {

    private int id;
    private String firstName;
    private String lastName;
    private String role;
    private String phone;
    private String email;

    public User(int id, String firstName, String lastName, String role, String phone, String email) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.phone = phone;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getRole() {
        return role;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }
}