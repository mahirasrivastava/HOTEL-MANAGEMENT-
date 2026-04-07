package com.hotel.ui;


public class CustomerPage extends BookingPanel {
    public CustomerPage(com.hotel.service.HotelService service, Runnable onBooked) {
        super(service, onBooked);
    }
}
