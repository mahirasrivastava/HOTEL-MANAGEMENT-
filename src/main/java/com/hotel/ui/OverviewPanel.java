package com.hotel.ui;

import com.hotel.service.HotelService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

public class OverviewPanel extends ScrollPane {

    private final HotelService service;
    private final VBox root = new VBox(24);

    public OverviewPanel(HotelService service) {
        this.service = service;
        setFitToWidth(true);
        setStyle("-fx-background-color: #f7fafc; -fx-background: #f7fafc;");
        root.setPadding(new Insets(32));
        setContent(root);
        refresh();
    }

    public void refresh() {
        root.getChildren().clear();

        // Title
        Text title = new Text("Dashboard Overview");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        title.setFill(Color.web("#1a1a2e"));

        Text sub = new Text("Live occupancy & revenue at a glance");
        sub.setFont(Font.font("Arial", 13));
        sub.setFill(Color.web("#718096"));

        VBox header = new VBox(4, title, sub);

        // Stat cards
        HBox cards = new HBox(20);
        cards.setAlignment(Pos.CENTER_LEFT);
        cards.getChildren().addAll(
            statCard("🛏️", "Total Rooms",     String.valueOf(service.totalRooms()),    "#3182ce", "#ebf8ff"),
            statCard("✅", "Available",         String.valueOf(service.availableCount()),"#38a169", "#f0fff4"),
            statCard("🔴", "Occupied",          String.valueOf(service.occupiedRooms()), "#e53e3e", "#fff5f5"),
            statCard("💰", "Revenue (Current)", "₹" + String.format("%.0f", service.totalRevenue()), "#d69e2e", "#fffff0")
        );

        // Recent bookings mini-table
        Text bTitle = new Text("Current Occupants");
        bTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 17));
        bTitle.setFill(Color.web("#2d3748"));

        VBox table = new VBox(0);
        table.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian,rgba(0,0,0,0.08),10,0,0,2);");
        table.getChildren().add(tableHeader());

        var bookings = service.getAllBookings();
        if (bookings.isEmpty()) {
            Text empty = new Text("  No active bookings.");
            empty.setFont(Font.font(13));
            empty.setFill(Color.GRAY);
            VBox eb = new VBox(empty);
            eb.setPadding(new Insets(16));
            table.getChildren().add(eb);
        } else {
            for (var c : bookings) {
                table.getChildren().add(tableRow(
                    c.getName(), "#" + c.getRoomNumber(), c.getCheckIn().toString(), c.getCheckOut().toString(),
                    "₹" + String.format("%.2f", c.getTotalBill())
                ));
            }
        }

        root.getChildren().addAll(header, cards, new VBox(10, bTitle, table));
    }

    private VBox statCard(String emoji, String label, String value, String accent, String bg) {
        Text e = new Text(emoji);
        e.setFont(Font.font(28));

        Text v = new Text(value);
        v.setFont(Font.font("Georgia", FontWeight.BOLD, 26));
        v.setFill(Color.web(accent));

        Text l = new Text(label);
        l.setFont(Font.font("Arial", 12));
        l.setFill(Color.web("#718096"));

        VBox card = new VBox(6, e, v, l);
        card.setPadding(new Insets(20, 24, 20, 24));
        card.setMinWidth(160);
        card.setStyle("-fx-background-color: " + bg + ";"
                + "-fx-background-radius: 14;"
                + "-fx-effect: dropshadow(gaussian,rgba(0,0,0,0.07),8,0,0,2);");
        return card;
    }

    private HBox tableHeader() {
        HBox h = rowBox("Guest", "Room", "Check-In", "Check-Out", "Bill");
        h.setStyle("-fx-background-color: #1a1a2e; -fx-background-radius: 12 12 0 0;");
        for (var node : h.getChildren()) {
            if (node instanceof Text t) {
                t.setFill(Color.WHITE);
                t.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            }
        }
        return h;
    }

    private HBox tableRow(String... cols) {
        HBox h = rowBox(cols);
        h.setStyle("-fx-border-color: transparent transparent #e2e8f0 transparent;");
        return h;
    }

    private HBox rowBox(String... cols) {
        HBox h = new HBox();
        h.setPadding(new Insets(10, 16, 10, 16));
        double[] widths = {200, 80, 110, 110, 120};
        for (int i = 0; i < cols.length; i++) {
            Text t = new Text(cols[i]);
            t.setFont(Font.font("Arial", 12));
            t.setFill(Color.web("#4a5568"));
            HBox cell = new HBox(t);
            cell.setMinWidth(widths[i]);
            cell.setAlignment(Pos.CENTER_LEFT);
            h.getChildren().add(cell);
        }
        return h;
    }
}
