package com.hotel.ui;

import com.hotel.model.Customer;
import com.hotel.model.Room;
import com.hotel.service.HotelService;
import com.hotel.util.BillGenerator;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

import java.util.List;
import java.util.stream.Collectors;

public class CheckoutPanel extends ScrollPane {

    private final HotelService service;
    private final VBox root = new VBox(24);

    private ComboBox<String> roomBox;
    private TextArea detailArea;
    private Label statusLabel;

    public CheckoutPanel(HotelService service) {
        this.service = service;
        setFitToWidth(true);
        setStyle("-fx-background-color: #f7fafc; -fx-background: #f7fafc;");
        root.setPadding(new Insets(32));
        setContent(root);
        refresh();
    }

    public void refresh() {
        root.getChildren().clear();

        Text title = new Text("Check Out");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        title.setFill(Color.web("#1a1a2e"));

        VBox card = card("🚪  Select Occupied Room");

        List<String> occupied = service.getAllBookings().stream()
                .map(c -> "#" + c.getRoomNumber() + " — " + c.getName())
                .collect(Collectors.toList());

        roomBox = new ComboBox<>(FXCollections.observableArrayList(occupied));
        roomBox.setPromptText("Select room to check out");
        roomBox.setMaxWidth(Double.MAX_VALUE);
        roomBox.setOnAction(e -> showDetails());

        detailArea = new TextArea();
        detailArea.setEditable(false);
        detailArea.setPrefRowCount(10);
        detailArea.setStyle("-fx-font-family: monospace; -fx-font-size: 12;");
        detailArea.setPromptText("Booking details will appear here...");

        statusLabel = new Label();
        statusLabel.setFont(Font.font(13));

        Button coBtn = dangerBtn("🚪  Checkout & Generate PDF Bill");
        coBtn.setOnAction(e -> doCheckout());

        card.getChildren().addAll(
            lbl("Occupied Rooms"), roomBox,
            lbl("Booking Details"), detailArea,
            coBtn, statusLabel
        );

        root.getChildren().addAll(title, card);
    }

    private void showDetails() {
        String sel = roomBox.getValue();
        if (sel == null) return;
        int roomNo = Integer.parseInt(sel.substring(1, sel.indexOf(' ')));
        service.getBooking(roomNo).ifPresent(c -> {
            Room r = service.getRoom(roomNo).orElse(null);
            String priceStr = r != null ? "₹" + String.format("%.2f", r.getPricePerNight()) : "N/A";
            detailArea.setText(
                "Guest       : " + c.getName()                  + "\n" +
                "Phone       : " + c.getPhone()                 + "\n" +
                "Email       : " + c.getEmail()                 + "\n" +
                "ID Proof    : " + c.getIdProof()               + "\n" +
                "Room        : #" + c.getRoomNumber()            + "\n" +
                "Type        : " + (r != null ? r.getType() : "N/A") + "\n" +
                "Price/Night : " + priceStr                     + "\n" +
                "Check-In    : " + c.getCheckIn()               + "\n" +
                "Check-Out   : " + c.getCheckOut()              + "\n" +
                "Nights      : " + c.getNights()                + "\n" +
                "Discount    : " + c.getDiscountType() + " (" + (int)c.getDiscountPct() + "%)" + "\n" +
                "──────────────────────────────────────\n" +
                "TOTAL BILL  : ₹" + String.format("%.2f", c.getTotalBill())
            );
        });
    }

    private void doCheckout() {
        String sel = roomBox.getValue();
        if (sel == null) {
            statusLabel.setTextFill(Color.RED);
            statusLabel.setText("Please select a room to check out.");
            return;
        }
        int roomNo = Integer.parseInt(sel.substring(1, sel.indexOf(' ')));
        Room room  = service.getRoom(roomNo).orElse(null);

        Customer c = service.checkoutRoom(roomNo);
        if (c == null) {
            statusLabel.setTextFill(Color.RED);
            statusLabel.setText("Checkout failed.");
            return;
        }

        // PDF generation
        try {
            String filename = BillGenerator.generateBill(c, room);
            statusLabel.setTextFill(Color.web("#276749"));
            statusLabel.setText("✔  Checked out successfully! Bill saved: " + filename);
        } catch (Exception ex) {
            statusLabel.setTextFill(Color.DARKORANGE);
            statusLabel.setText("Checked out, but PDF failed: " + ex.getMessage());
        }

        detailArea.clear();
        refresh();
    }

    // ---------------------------------------------------------------- helpers
    private VBox card(String heading) {
        Text t = new Text(heading);
        t.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        t.setFill(Color.web("#2d3748"));
        VBox c = new VBox(12, t);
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

    private Button dangerBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: #c53030; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-size: 13; -fx-cursor: hand; -fx-padding: 10 24 10 24;");
        b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: #9b2c2c; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-size: 13; -fx-cursor: hand; -fx-padding: 10 24 10 24;"));
        b.setOnMouseExited(e  -> b.setStyle("-fx-background-color: #c53030; -fx-text-fill: white; "
                + "-fx-background-radius: 8; -fx-font-size: 13; -fx-cursor: hand; -fx-padding: 10 24 10 24;"));
        return b;
    }
}
