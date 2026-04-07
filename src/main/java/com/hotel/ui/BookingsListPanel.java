package com.hotel.ui;

import com.hotel.model.Customer;
import com.hotel.service.HotelService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

import java.util.List;

public class BookingsListPanel extends ScrollPane {

    private final HotelService service;
    private final VBox root = new VBox(24);

    public BookingsListPanel(HotelService service) {
        this.service = service;
        setFitToWidth(true);
        setStyle("-fx-background-color: #f7fafc; -fx-background: #f7fafc;");
        root.setPadding(new Insets(32));
        setContent(root);
        refresh();
    }

    public void refresh() {
        root.getChildren().clear();

        Text title = new Text("All Active Bookings");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        title.setFill(Color.web("#1a1a2e"));

        List<Customer> bookings = service.getAllBookings();

        Text subtext = new Text(bookings.size() + " active booking(s)");
        subtext.setFont(Font.font("Arial", 13));
        subtext.setFill(Color.web("#718096"));

        VBox tableCard = new VBox(0);
        tableCard.setStyle("-fx-background-color: white; -fx-background-radius: 14; "
                + "-fx-effect: dropshadow(gaussian,rgba(0,0,0,0.07),10,0,0,2);");

        tableCard.getChildren().add(headerRow());

        if (bookings.isEmpty()) {
            Text empty = new Text("  No bookings found.");
            empty.setFont(Font.font(13));
            empty.setFill(Color.GRAY);
            VBox eb = new VBox(empty);
            eb.setPadding(new Insets(20));
            tableCard.getChildren().add(eb);
        } else {
            for (Customer c : bookings) {
                tableCard.getChildren().add(dataRow(c));
            }
        }

        root.getChildren().addAll(title, subtext, tableCard);
    }

    private HBox headerRow() {
        return buildRow(true,
            "Guest Name", "Room #", "Type via Service", "Check-In", "Check-Out", "Nights", "Discount", "Bill (₹)");
    }

    private HBox dataRow(Customer c) {
        return buildRow(false,
            c.getName(),
            "#" + c.getRoomNumber(),
            "Room #" + c.getRoomNumber(),
            c.getCheckIn().toString(),
            c.getCheckOut().toString(),
            String.valueOf(c.getNights()),
            c.getDiscountType() + " " + (int)c.getDiscountPct() + "%",
            String.format("%.2f", c.getTotalBill())
        );
    }

    private HBox buildRow(boolean header, String... cols) {
        HBox h = new HBox();
        h.setPadding(new Insets(10, 16, 10, 16));
        h.setStyle(header
            ? "-fx-background-color: #1a1a2e; -fx-background-radius: 14 14 0 0;"
            : "-fx-border-color: transparent transparent #edf2f7 transparent;");

        double[] widths = {160, 70, 110, 100, 100, 60, 110, 100};
        for (int i = 0; i < cols.length; i++) {
            Text t = new Text(cols[i]);
            t.setFont(Font.font("Arial", header ? FontWeight.BOLD : FontWeight.NORMAL, 11));
            t.setFill(header ? Color.WHITE : Color.web("#4a5568"));
            HBox cell = new HBox(t);
            cell.setMinWidth(i < widths.length ? widths[i] : 100);
            cell.setAlignment(Pos.CENTER_LEFT);
            h.getChildren().add(cell);
        }
        return h;
    }
}
