package com.hotel.ui;

import com.hotel.model.Customer;
import com.hotel.service.HotelService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class NotificationsPanel extends BorderPane {

    // ✅ Plain class instead of record (avoids Java 16+ requirement)
    private static class AlertItem {
        final String message;
        final String bg;
        final String dot;
        AlertItem(String message, String bg, String dot) {
            this.message = message;
            this.bg      = bg;
            this.dot     = dot;
        }
    }

    public NotificationsPanel(HotelService service) {
        setPadding(new Insets(30));
        setStyle("-fx-background-color: #f0f4f8;");

        // ── Title ──────────────────────────────────────────────
        Label title    = new Label("Notifications");
        Label subtitle = new Label("Today's alerts & reminders — " + LocalDate.now());
        title.setStyle("-fx-font-size:22px;-fx-font-weight:bold;-fx-text-fill:#1a202c;");
        subtitle.setStyle("-fx-font-size:13px;-fx-text-fill:#718096;");

        VBox header = new VBox(4, title, subtitle);
        header.setPadding(new Insets(0, 0, 24, 0));
        setTop(header);

        // ── Build alerts ───────────────────────────────────────
        List<AlertItem> alerts = new ArrayList<>();
        LocalDate today        = LocalDate.now();
        LocalDate tomorrow     = today.plusDays(1);

        // ✅ getAllBookings() returns List<Customer>
        // ✅ getCheckIn() and getCheckOut() are the correct method names
        List<Customer> customers = service.getAllBookings();

        for (Customer c : customers) {
            String guest = c.getName();
            String room  = "#" + c.getRoomNumber();

            // Checkout TODAY
            if (today.equals(c.getCheckOut())) {
                alerts.add(new AlertItem(
                    "🔴  " + guest + " (Room " + room + ") checks out TODAY",
                    "#fff5f5", "#e53e3e"
                ));
            }

            // Checkout TOMORROW
            if (tomorrow.equals(c.getCheckOut())) {
                alerts.add(new AlertItem(
                    "🟡  " + guest + " (Room " + room + ") checks out tomorrow",
                    "#fffff0", "#d69e2e"
                ));
            }

            // Check-in TODAY
            if (today.equals(c.getCheckIn())) {
                alerts.add(new AlertItem(
                    "🟢  " + guest + " is checking in TODAY to Room " + room,
                    "#f0fff4", "#38a169"
                ));
            }

            // Long stay (> 10 nights)
            if (c.getNights() > 10) {
                alerts.add(new AlertItem(
                    "🔵  " + guest + " has a long stay (" + c.getNights() + " nights) in Room " + room,
                    "#ebf8ff", "#2b6cb0"
                ));
            }
        }

        // Always show housekeeping reminder
        alerts.add(new AlertItem(
            "🧹  Housekeeping: ensure all vacant rooms are cleaned",
            "#faf5ff", "#6b46c1"
        ));

        // ── Render ─────────────────────────────────────────────
        VBox list = new VBox(12);

        if (alerts.size() == 1) { // only housekeeping = nothing urgent
            Label none = new Label("✅  No urgent alerts for today. Everything looks good!");
            none.setStyle(
                "-fx-font-size:14px;-fx-text-fill:#38a169;" +
                "-fx-padding:20;-fx-background-color:white;" +
                "-fx-background-radius:10;"
            );
            list.getChildren().add(none);
        } else {
            Label badge = new Label(alerts.size() + " alert" + (alerts.size() > 1 ? "s" : ""));
            badge.setStyle(
                "-fx-background-color:#e53e3e;-fx-text-fill:white;" +
                "-fx-font-size:11px;-fx-font-weight:bold;" +
                "-fx-padding:3 10 3 10;-fx-background-radius:20;"
            );
            list.getChildren().add(badge);
        }

        for (AlertItem a : alerts) {
            list.getChildren().add(alertCard(a));
        }

        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background:transparent;-fx-background-color:transparent;");
        scroll.setPadding(new Insets(0));
        setCenter(scroll);
    }

    private HBox alertCard(AlertItem alert) {
        Region strip = new Region();
        strip.setPrefWidth(4);
        strip.setMinWidth(4);
        strip.setStyle(
            "-fx-background-color:" + alert.dot + ";" +
            "-fx-background-radius:4 0 0 4;"
        );

        Label msg = new Label(alert.message);
        msg.setWrapText(true);
        msg.setStyle("-fx-font-size:13.5px;-fx-text-fill:#2d3748;");
        HBox.setHgrow(msg, Priority.ALWAYS);

        HBox card = new HBox(12, strip, msg);
        card.setPadding(new Insets(14, 18, 14, 0));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle(
            "-fx-background-color:" + alert.bg + ";" +
            "-fx-background-radius:10;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.06),8,0,0,2);"
        );
        return card;
    }
}