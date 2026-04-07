package com.hotel.ui;

import com.hotel.model.Room;
import com.hotel.service.HotelService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class BookingPanel extends ScrollPane {

    private final HotelService service;
    private final Runnable onBooked;

    private final VBox root = new VBox(24);

    private TextField nameField, phoneField, emailField, idField;
    private ComboBox<String> roomBox, discountBox;
    private DatePicker checkInPicker, checkOutPicker;
    private Label statusLabel, previewLabel;

    public BookingPanel(HotelService service, Runnable onBooked) {
        this.service  = service;
        this.onBooked = onBooked;
        setFitToWidth(true);
        setStyle("-fx-background-color: #f7fafc; -fx-background: #f7fafc;");
        root.setPadding(new Insets(32));
        setContent(root);
        refresh();
    }

    public void refresh() {
        root.getChildren().clear();

        Text title = new Text("New Booking");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        title.setFill(Color.web("#1a1a2e"));

        VBox formCard = card("📋  Guest Details");

        GridPane form = new GridPane();
        form.setHgap(16); form.setVgap(12);

        nameField  = new TextField(); nameField.setPromptText("Full name");
        phoneField = new TextField(); phoneField.setPromptText("Phone number");
        emailField = new TextField(); emailField.setPromptText("Email address");
        idField    = new TextField(); idField.setPromptText("Aadhaar / Passport No.");

        List<String> availRooms = service.getAvailableRooms().stream()
                .map(r -> "#" + r.getRoomNumber() + " - " + r.getType() + " (₹" + (int)r.getPricePerNight() + "/night)")
                .collect(Collectors.toList());
        roomBox = new ComboBox<>(FXCollections.observableArrayList(availRooms));
        roomBox.setPromptText("Select available room");
        roomBox.setMaxWidth(Double.MAX_VALUE);
        roomBox.setOnAction(e -> updatePreview());

        discountBox = new ComboBox<>(FXCollections.observableArrayList(
                "NONE (0%)", "MEMBER (10%)", "SENIOR (15%)", "PROMO (20%)"));
        discountBox.setValue("NONE (0%)");
        discountBox.setOnAction(e -> updatePreview());

        checkInPicker  = new DatePicker(LocalDate.now());
        checkOutPicker = new DatePicker(LocalDate.now().plusDays(1));
        checkInPicker.setOnAction(e  -> updatePreview());
        checkOutPicker.setOnAction(e -> updatePreview());

        form.addRow(0, lbl("Guest Name"),  nameField,      lbl("Phone"),    phoneField);
        form.addRow(1, lbl("Email"),       emailField,     lbl("ID Proof"), idField);
        form.addRow(2, lbl("Room"),        roomBox,        lbl("Discount"), discountBox);
        form.addRow(3, lbl("Check-In"),    checkInPicker,  lbl("Check-Out"),checkOutPicker);

        ColumnConstraints cc = new ColumnConstraints(110);
        ColumnConstraints cf = new ColumnConstraints(200);
        form.getColumnConstraints().addAll(cc, cf, cc, cf);

        // Bill preview
        previewLabel = new Label("Select a room and dates to see bill estimate.");
        previewLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        previewLabel.setTextFill(Color.web("#2b6cb0"));
        previewLabel.setStyle("-fx-background-color: #ebf8ff; -fx-background-radius: 8; -fx-padding: 10 16 10 16;");

        statusLabel = new Label();
        statusLabel.setFont(Font.font(13));

        Button bookBtn = primaryBtn("✔  Confirm Booking");
        bookBtn.setOnAction(e -> doBook());

        formCard.getChildren().addAll(form, previewLabel, bookBtn, statusLabel);
        root.getChildren().addAll(title, formCard);
    }

    private void updatePreview() {
        try {
            String sel = roomBox.getValue();
            if (sel == null) return;
            int roomNo = Integer.parseInt(sel.substring(1, sel.indexOf(' ')));
            Room r = service.getRoom(roomNo).orElse(null);
            if (r == null) return;

            LocalDate ci = checkInPicker.getValue();
            LocalDate co = checkOutPicker.getValue();
            if (ci == null || co == null || !co.isAfter(ci)) return;

            long nights = ci.until(co).getDays();
            double base = nights * r.getPricePerNight();
            double pct  = resolveDiscount();
            double disc = base * pct / 100.0;
            double total = base - disc;

            previewLabel.setText(String.format(
                "🧾  %d night(s) × ₹%.0f = ₹%.0f  |  Discount %.0f%%  →  Total: ₹%.2f",
                nights, r.getPricePerNight(), base, pct, total));
        } catch (Exception ignored) {}
    }

    private void doBook() {
        statusLabel.setText("");
        String name  = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String id    = idField.getText().trim();
        String sel   = roomBox.getValue();

        if (name.isEmpty() || phone.isEmpty() || sel == null || checkInPicker.getValue() == null
                || checkOutPicker.getValue() == null) {
            statusLabel.setTextFill(Color.RED);
            statusLabel.setText("Please fill all required fields.");
            return;
        }

        LocalDate ci = checkInPicker.getValue();
        LocalDate co = checkOutPicker.getValue();
        if (!co.isAfter(ci)) {
            statusLabel.setTextFill(Color.RED);
            statusLabel.setText("Check-out must be after check-in.");
            return;
        }

        int roomNo = Integer.parseInt(sel.substring(1, sel.indexOf(' ')));
        String discount = discountCode();

        boolean ok = service.bookRoom(name, phone, email, id, roomNo, ci, co, discount);
        if (ok) {
            statusLabel.setTextFill(Color.web("#276749"));
            statusLabel.setText("✔  Room #" + roomNo + " booked for " + name + "!");
            nameField.clear(); phoneField.clear(); emailField.clear(); idField.clear();
            refresh();
            onBooked.run();
        } else {
            statusLabel.setTextFill(Color.RED);
            statusLabel.setText("Booking failed — room may no longer be available.");
        }
    }

    private double resolveDiscount() {
        if (discountBox.getValue() == null) return 0;
        return switch (discountCode()) {
            case "MEMBER" -> 10; case "SENIOR" -> 15; case "PROMO" -> 20; default -> 0;
        };
    }

    private String discountCode() {
        if (discountBox.getValue() == null) return "NONE";
        return discountBox.getValue().split(" ")[0];
    }

    // ---------------------------------------------------------------- helpers
    private VBox card(String heading) {
        Text t = new Text(heading);
        t.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        t.setFill(Color.web("#2d3748"));
        VBox c = new VBox(14, t);
        c.setPadding(new Insets(20, 24, 20, 24));
        c.setStyle("-fx-background-color: white; -fx-background-radius: 14; "
                + "-fx-effect: dropshadow(gaussian,rgba(0,0,0,0.07),10,0,0,2);");
        return c;
    }

    private Label lbl(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        l.setTextFill(Color.web("#4a5568"));
        return l;
    }

    private Button primaryBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: #276749; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-size: 13; -fx-cursor: hand; -fx-padding: 10 24 10 24;");
        b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: #22543d; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-size: 13; -fx-cursor: hand; -fx-padding: 10 24 10 24;"));
        b.setOnMouseExited(e  -> b.setStyle("-fx-background-color: #276749; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-size: 13; -fx-cursor: hand; -fx-padding: 10 24 10 24;"));
        return b;
    }
}
