package com.hotel.ui;

import com.hotel.model.Room;
import com.hotel.service.HotelService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class RoomPanel extends ScrollPane {

    private final HotelService service;
    private final VBox root = new VBox(25);

    private TextField numField, amenField, priceField;
    private ComboBox<String> typeBox;
    private Label statusLabel;

    public RoomPanel(HotelService service) {
        this.service = service;

        setFitToWidth(true);
        root.setPadding(new Insets(30));
        root.getStyleClass().add("main-content");

        setContent(root);
        refresh();
    }

    public void refresh() {
        root.getChildren().clear();

        // ===== TITLE =====
        Label title = new Label("Room Management");
        title.getStyleClass().add("page-title");

        // ===== ADD ROOM CARD =====
        VBox addCard = new VBox(15);
        addCard.getStyleClass().add("card");

        Label addTitle = new Label("Add New Room");
        addTitle.getStyleClass().add("section-heading");

        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(12);

        numField = new TextField();
        numField.setPromptText("Room Number");

        typeBox = new ComboBox<>(FXCollections.observableArrayList(
                "Single", "Double", "Deluxe", "Suite"));
        typeBox.setPromptText("Select Type");

        priceField = new TextField();
        priceField.setPromptText("Price");

        amenField = new TextField();
        amenField.setPromptText("Amenities");

        form.addRow(0, new Label("Room No"), numField,
                      new Label("Type"), typeBox);
        form.addRow(1, new Label("Price"), priceField,
                      new Label("Amenities"), amenField);

        statusLabel = new Label();

        Button addBtn = new Button("Add Room");
        addBtn.getStyleClass().add("button");

        addBtn.setOnAction(e -> addRoom());

        addCard.getChildren().addAll(addTitle, form, addBtn, statusLabel);

        // ===== TABLE =====
        VBox tableCard = new VBox(15);
        tableCard.getStyleClass().add("card");

        Label tableTitle = new Label("All Rooms (" + service.getAllRooms().size() + ")");
        tableTitle.getStyleClass().add("section-heading");

        VBox table = new VBox();

        // Header
        table.getChildren().add(row(true, "Room #", "Type", "Price", "Amenities", "Status"));

        for (Room r : service.getAllRooms()) {
            table.getChildren().add(row(false,
                    "#" + r.getRoomNumber(),
                    r.getType(),
                    "₹" + r.getPricePerNight(),
                    r.getAmenities(),
                    r.isAvailable() ? "Available" : "Occupied"
            ));
        }

        tableCard.getChildren().addAll(tableTitle, table);

        root.getChildren().addAll(title, addCard, tableCard);
    }

    private void addRoom() {
        statusLabel.setText("");

        // remove old error styles
        numField.getStyleClass().remove("input-error");
        priceField.getStyleClass().remove("input-error");

        try {
            int num = Integer.parseInt(numField.getText());
            double price = Double.parseDouble(priceField.getText());

            if (typeBox.getValue() == null || amenField.getText().isEmpty()) {
                statusLabel.setText("Fill all fields!");
                statusLabel.getStyleClass().add("alert-danger");
                return;
            }

            service.addRoom(new Room(num, typeBox.getValue(), price, amenField.getText()));

            statusLabel.setText("Room added successfully!");
            statusLabel.getStyleClass().add("alert-success");

            numField.clear();
            priceField.clear();
            amenField.clear();
            typeBox.setValue(null);

            refresh();

        } catch (Exception e) {
            numField.getStyleClass().add("input-error");
            priceField.getStyleClass().add("input-error");

            statusLabel.setText("Invalid input!");
            statusLabel.getStyleClass().add("alert-danger");
        }
    }

    // ===== ROW DESIGN =====
    private HBox row(boolean header, String... values) {
        HBox row = new HBox();
        row.setPadding(new Insets(10));
        row.setSpacing(20);

        if (header) {
            row.setStyle("-fx-background-color: #1b2a4a;");
        } else {
            row.setStyle("-fx-border-color: #e5e7eb;");
        }

        for (String val : values) {
            Label lbl = new Label(val);
            lbl.setPrefWidth(120);

            if (header) {
                lbl.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
            }

            row.getChildren().add(lbl);
        }

        // ===== STATUS COLOR FEATURE =====
        if (!header) {
            if (values[4].equals("Available")) {
                row.getStyleClass().add("room-available");
            } else {
                row.getStyleClass().add("room-occupied");
            }
        }

        return row;
    }
}