package com.example.relebohilemarupingfarmcaresystem.model;

public class Report {
    private int id;
    private String animal;
    private String symptoms;
    private String status;
    private String date;

    public Report(int id, String animal, String symptoms, String status, String date) {
        this.id = id;
        this.animal = animal;
        this.symptoms = symptoms;
        this.status = status;
        this.date = date;
    }

    public int getId() { return id; }
    public String getAnimal() { return animal; }
    public String getSymptoms() { return symptoms; }
    public String getStatus() { return status; }
    public String getDate() { return date; }
}
