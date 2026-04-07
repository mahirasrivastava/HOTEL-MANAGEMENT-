package com.hotel.model;

import java.time.LocalDate;

public class Customer {
    private String name;
    private String phone;
    private String email;
    private String idProof;        // Aadhaar / Passport
    private int roomNumber;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private double totalBill;
    private String discountType;   // NONE, MEMBER, SENIOR, PROMO
    private double discountPct;

    public Customer(String name, String phone, String email, String idProof,
                    int roomNumber, LocalDate checkIn, LocalDate checkOut,
                    double pricePerNight, String discountType) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.idProof = idProof;
        this.roomNumber = roomNumber;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.discountType = discountType;
        this.discountPct = resolveDiscount(discountType);

        long nights = checkIn.until(checkOut).getDays();
        if (nights <= 0) nights = 1;
        double base = nights * pricePerNight;
        this.totalBill = base - (base * discountPct / 100.0);
    }

    private double resolveDiscount(String type) {
        return switch (type) {
            case "MEMBER"  -> 10.0;
            case "SENIOR"  -> 15.0;
            case "PROMO"   -> 20.0;
            default        -> 0.0;
        };
    }

    // Getters
    public String getName()        { return name; }
    public String getPhone()       { return phone; }
    public String getEmail()       { return email; }
    public String getIdProof()     { return idProof; }
    public int getRoomNumber()     { return roomNumber; }
    public LocalDate getCheckIn()  { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public double getTotalBill()   { return totalBill; }
    public String getDiscountType(){ return discountType; }
    public double getDiscountPct() { return discountPct; }

    public long getNights() {
        long n = checkIn.until(checkOut).getDays();
        return n <= 0 ? 1 : n;
    }

    
}
