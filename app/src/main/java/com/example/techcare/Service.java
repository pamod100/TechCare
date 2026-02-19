package com.example.techcare;

public class Service {
    private String name;
    private int cost;
    private String[] deviceTypes;
    private String description;
    private String image;

    public Service(String name, int cost, String[] deviceTypes, String description, String image) {
        this.name = name;
        this.cost = cost;
        this.deviceTypes = deviceTypes;
        this.description = description;
        this.image = image;
    }

    public String getName() {
        return name;
    }

    public int getCost() {
        return cost;
    }

    public String[] getDeviceTypes() {
        return deviceTypes;
    }

    public String getDescription() {
        return description;
    }

    public String getImage() {
        return image;
    }
}
