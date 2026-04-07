
package com.hotel.model;

public class Room {
    private int roomNumber;
    private String type;         // Single, Double, Suite, Deluxe
    private double pricePerNight;
    private boolean available;
    private String amenities;

    public Room(int roomNumber, String type, double pricePerNight, String amenities) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerNight = pricePerNight;
        this.available = true;
        this.amenities = amenities;
    }

    // Getters & Setters
    public int getRoomNumber()            { return roomNumber; }
    public String getType()               { return type; }
    public double getPricePerNight()      { return pricePerNight; }
    public boolean isAvailable()          { return available; }
    public void setAvailable(boolean v)   { this.available = v; }
    public String getAmenities()          { return amenities; }

    @Override
    public String toString() {
        return "Room #" + roomNumber + " [" + type + "] - ₹" + pricePerNight + "/night | "
                + (available ? "Available" : "Occupied") + " | " + amenities;
    }
}
