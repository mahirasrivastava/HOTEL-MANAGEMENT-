package com.hotel.ui;

import com.hotel.service.HotelService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.time.LocalDate;

public class ReportsPanel extends VBox {

    private final HotelService service;

    private Label totalLabel;
    private Label bookedLabel;
    private Label availableLabel;

    private Button notificationBtn;

    public ReportsPanel(HotelService service) {
        this.service = service;

        setSpacing(15);
        setPadding(new Insets(20));

        Label title = new Label("Reports & Analytics");
        title.setFont(new Font(22));

        // 🔔 Notification button
        notificationBtn = new Button();
        notificationBtn.setAlignment(Pos.CENTER_LEFT);
        notificationBtn.setMaxWidth(Double.MAX_VALUE);
        notificationBtn.setStyle("-fx-padding:10;");

        notificationBtn.setOnAction(e -> showNotificationsPopup());

        totalLabel = new Label();
        bookedLabel = new Label();
        availableLabel = new Label();

        getChildren().addAll(title, notificationBtn, totalLabel, bookedLabel, availableLabel);

        refresh();
    }

    public void refresh() {

        int totalRooms = (int) service.totalRooms();
        int bookedRooms = (int) service.occupiedRooms();
        int availableRooms = (int) service.availableCount();

        totalLabel.setText("Total Rooms: " + totalRooms);
        bookedLabel.setText("Booked Rooms: " + bookedRooms);
        availableLabel.setText("Available Rooms: " + availableRooms);

        // 🔥 update notification count
        long todayCheckouts = service.getAllBookings().stream()
                .filter(c -> LocalDate.now().equals(c.getCheckOut()))
                .count();

        if (todayCheckouts > 0) {
            notificationBtn.setText("🔔 Notifications 🔴 " + todayCheckouts);
        } else {
            notificationBtn.setText("🔔 Notifications");
        }
    }

    // 🔥 Simple popup (you can replace with panel later)
    private void showNotificationsPopup() {

        long todayCheckouts = service.getAllBookings().stream()
                .filter(c -> LocalDate.now().equals(c.getCheckOut()))
                .count();

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Notifications");

        if (todayCheckouts > 0) {
            alert.setHeaderText("Today's Checkouts");
            alert.setContentText(todayCheckouts + " guest(s) checking out today.");
        } else {
            alert.setHeaderText("No Notifications");
            alert.setContentText("No checkouts scheduled today.");
        }

        alert.showAndWait();
    }
}