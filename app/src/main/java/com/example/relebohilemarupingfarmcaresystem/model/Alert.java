package com.example.relebohilemarupingfarmcaresystem.model;

public class Alert {
    private int id;
    private String title;
    private String message;
    private String date;
    private String createdBy;

    public Alert(int id, String title, String message, String date, String createdBy) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.date = date;
        this.createdBy = createdBy;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getDate() { return date; }
    public String getCreatedBy() { return createdBy; }
}
