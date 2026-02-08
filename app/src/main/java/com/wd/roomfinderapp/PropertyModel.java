package com.wd.roomfinderapp;



public class PropertyModel {

    private String name, rooms, rent, location, imagePath;

    public PropertyModel(String name, String rooms, String rent, String location, String imagePath) {
        this.name = name;
        this.rooms = rooms;
        this.rent = rent;
        this.location = location;
        this.imagePath = imagePath;
    }

    public String getName() { return name; }
    public String getRooms() { return rooms; }
    public String getRent() { return rent; }
    public String getLocation() { return location; }
    public String getImagePath() { return imagePath; }
}
