package com.hotel.service;

import com.hotel.model.Customer;
import com.hotel.model.Room;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class HotelService {

    private final Map<Integer, Room> rooms = new LinkedHashMap<>();
    private final List<Customer> bookings = new ArrayList<>();

    private static final String FILE_NAME = "bookings.dat";

    // ------------------------------------------------------------------ constructor
    public HotelService() {
        addRoom(new Room(101, "Single", 1200, "WiFi, TV"));
        addRoom(new Room(102, "Single", 1200, "WiFi, TV"));
        addRoom(new Room(201, "Double", 2200, "WiFi, TV, AC"));
        addRoom(new Room(202, "Double", 2200, "WiFi, TV, AC"));
        addRoom(new Room(301, "Deluxe", 3500, "WiFi, TV, AC, Mini-Bar"));
        addRoom(new Room(302, "Deluxe", 3500, "WiFi, TV, AC, Mini-Bar"));
        addRoom(new Room(401, "Suite", 6000, "WiFi, TV, AC, Mini-Bar, Jacuzzi"));
        addRoom(new Room(402, "Suite", 6000, "WiFi, TV, AC, Mini-Bar, Jacuzzi, Sea View"));

        loadBookingsFromFile();
    }

    // ------------------------------------------------------------------ FILE HANDLING

    private void saveBookingsToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(bookings);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadBookingsFromFile() {
        File file = new File(FILE_NAME);

        if (!file.exists()) return;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            List<Customer> data = (List<Customer>) ois.readObject();
            bookings.clear();
            bookings.addAll(data);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------------------------------------------------------ rooms
    public void addRoom(Room room) {
        rooms.put(room.getRoomNumber(), room);
    }

    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms.values());
    }

    public List<Room> getAvailableRooms() {
        return rooms.values().stream()
                .filter(room -> isRoomAvailable(room.getRoomNumber(), LocalDate.now(), LocalDate.now().plusDays(1)))
                .collect(Collectors.toList());
    }

    public Optional<Room> getRoom(int number) {
        return Optional.ofNullable(rooms.get(number));
    }

    // --------------------------------------------------------------- bookings

    public boolean isRoomAvailable(int roomNumber, LocalDate newCheckIn, LocalDate newCheckOut) {
        for (Customer c : bookings) {
            if (c.getRoomNumber() == roomNumber) {

                LocalDate existingCheckIn = c.getCheckIn();
                LocalDate existingCheckOut = c.getCheckOut();

                if (newCheckIn.isBefore(existingCheckOut) &&
                        newCheckOut.isAfter(existingCheckIn)) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean bookRoom(String name, String phone, String email, String idProof,
                            int roomNumber, LocalDate checkIn, LocalDate checkOut,
                            String discountType) {

        Room room = rooms.get(roomNumber);
        if (room == null) return false;

        if (!isRoomAvailable(roomNumber, checkIn, checkOut)) return false;

        Customer c = new Customer(name, phone, email, idProof,
                roomNumber, checkIn, checkOut, room.getPricePerNight(), discountType);

        bookings.add(c);

        // ✅ SAVE AFTER BOOKING
        saveBookingsToFile();

        return true;
    }

    public Customer checkoutRoom(int roomNumber) {

        Iterator<Customer> iterator = bookings.iterator();

        while (iterator.hasNext()) {
            Customer c = iterator.next();
            if (c.getRoomNumber() == roomNumber) {
                iterator.remove();

                // ✅ SAVE AFTER CHECKOUT
                saveBookingsToFile();

                return c;
            }
        }
        return null;
    }

    public List<Customer> getAllBookings() {
        return new ArrayList<>(bookings);
    }

    public Optional<Customer> getBooking(int roomNumber) {
        return bookings.stream()
                .filter(c -> c.getRoomNumber() == roomNumber)
                .findFirst();
    }

    // ------------------------------------------------------------- statistics
    public long totalRooms() {
        return rooms.size();
    }

    public long occupiedRooms() {
        return bookings.size();
    }

    public long availableCount() {
        return totalRooms() - occupiedRooms();
    }

    public double totalRevenue() {
        return bookings.stream()
                .mapToDouble(Customer::getTotalBill)
                .sum();
    }

    public List<Customer> searchCustomerByName(String name) {
        List<Customer> result = new ArrayList<>();

        for (Customer c : bookings) {
            if (c.getName().toLowerCase().contains(name.toLowerCase())) {
                result.add(c);
            }
        }
        return result;
    }

    public int getOccupiedRoomCount() {
        return bookings.size();
    }
}