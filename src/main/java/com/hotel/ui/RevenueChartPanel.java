package com.hotel.ui;

import com.hotel.model.Customer;
import com.hotel.service.HotelService;

import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.geometry.Insets;

import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;

public class RevenueChartPanel extends BorderPane {

    public RevenueChartPanel(HotelService service) {
        setPadding(new Insets(30));
        setStyle("-fx-background-color: #f0f4f8;");

        // ── Title ──────────────────────────────────────────────
        Label title    = new Label("Revenue Overview");
        Label subtitle = new Label("Monthly earnings from all bookings");
        title.setStyle("-fx-font-size:22px;-fx-font-weight:bold;-fx-text-fill:#1a202c;");
        subtitle.setStyle("-fx-font-size:13px;-fx-text-fill:#718096;");

        VBox header = new VBox(4, title, subtitle);
        header.setPadding(new Insets(0, 0, 20, 0));
        setTop(header);

        // ── Build monthly revenue map ──────────────────────────
        Map<Month, Double> monthlyRevenue = new LinkedHashMap<>();
        for (Month m : Month.values()) monthlyRevenue.put(m, 0.0);

        // ✅ getAllBookings() returns List<Customer>, getCheckIn() is correct
        List<Customer> allCustomers = service.getAllBookings();
        for (Customer c : allCustomers) {
            if (c.getCheckIn() != null) {
                Month month = c.getCheckIn().getMonth();
                monthlyRevenue.merge(month, c.getTotalBill(), Double::sum);
            }
        }

        // ── Bar Chart ──────────────────────────────────────────
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis   yAxis = new NumberAxis();
        xAxis.setLabel("Month");
        yAxis.setLabel("Revenue (₹)");

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Monthly Revenue — " + java.time.Year.now());
        chart.setLegendVisible(false);
        chart.setAnimated(true);
        chart.setPrefHeight(420);
        chart.setStyle(
            "-fx-background-color:white;" +
            "-fx-background-radius:12;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.08),10,0,0,2);"
        );

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Revenue");

        for (Map.Entry<Month, Double> entry : monthlyRevenue.entrySet()) {
            String monthName = entry.getKey()
                    .getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            series.getData().add(new XYChart.Data<>(monthName, entry.getValue()));
        }
        chart.getData().add(series);

        // ── Summary Cards ──────────────────────────────────────
        double totalRevenue = monthlyRevenue.values().stream()
                                .mapToDouble(Double::doubleValue).sum();
        double maxMonthRev  = monthlyRevenue.values().stream()
                                .mapToDouble(Double::doubleValue).max().orElse(0);
        Month bestMonth     = monthlyRevenue.entrySet().stream()
                                .max(Map.Entry.comparingByValue())
                                .map(Map.Entry::getKey).orElse(Month.JANUARY);

        HBox cards = new HBox(16,
            summaryCard("Total Revenue",       String.format("₹%.0f", totalRevenue), "#2b6cb0"),
            summaryCard("Best Month",          bestMonth.getDisplayName(TextStyle.FULL, Locale.ENGLISH), "#276749"),
            summaryCard("Best Month Revenue",  String.format("₹%.0f", maxMonthRev), "#744210")
        );
        cards.setPadding(new Insets(20, 0, 0, 0));

        setCenter(new VBox(16, chart, cards));
    }

    private VBox summaryCard(String label, String value, String color) {
        Label val = new Label(value);
        Label lbl = new Label(label);
        val.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:" + color + ";");
        lbl.setStyle("-fx-font-size:12px;-fx-text-fill:#718096;");

        VBox card = new VBox(4, val, lbl);
        card.setPadding(new Insets(16, 24, 16, 24));
        card.setStyle(
            "-fx-background-color:white;" +
            "-fx-background-radius:10;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.07),8,0,0,2);"
        );
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }
}