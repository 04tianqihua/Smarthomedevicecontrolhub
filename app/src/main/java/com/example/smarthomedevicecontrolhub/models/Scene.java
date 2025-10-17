package com.example.smarthomedevicecontrolhub.models;

public class Scene {
    private int id;
    private String name;
    private String description;
    private boolean isActive;

    public Scene(int id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.isActive = false;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
