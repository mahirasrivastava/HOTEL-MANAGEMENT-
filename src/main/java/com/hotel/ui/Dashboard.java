package com.hotel.ui;

import com.hotel.service.HotelService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.transform.Scale;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Dashboard extends BorderPane {

    private final HotelService service;

    private OverviewPanel      overviewPanel;
    private RoomPanel          roomPanel;
    private BookingPanel       bookingPanel;
    private CheckoutPanel      checkoutPanel;
    private BookingsListPanel  listPanel;
    private ReportsPanel       reportsPanel;
    private SearchPanel        searchPanel;

    private final StackPane content = new StackPane();
    private Button activeBtn = null;

    private Label occupancyLabel;

    public Dashboard(HotelService service) {
        this.service = service;
        this.getStyleClass().add("root");

        setLeft(buildSidebar());
        setCenter(content);

        showOverview();
    }

    // ─────────────────────────────────────────────
    // GLOBAL REFRESH
    // ─────────────────────────────────────────────
    public void refreshAll() {

        if (overviewPanel != null) overviewPanel.refresh();
        if (listPanel != null) listPanel.refresh();
        if (roomPanel != null) roomPanel.refresh();

        if (occupancyLabel != null) {
            long occupied = service.occupiedRooms();
            long total    = service.totalRooms();
            occupancyLabel.setText("🏠  " + occupied + "/" + total + " rooms occupied");
        }
    }

    // ─────────────────────────────────────────────
    // SIDEBAR
    // ─────────────────────────────────────────────
    private VBox buildSidebar() {
        VBox sidebar = new VBox(0);
        sidebar.setPrefWidth(225);
        sidebar.getStyleClass().add("sidebar");

        VBox brand = new VBox(10);
        brand.setPadding(new Insets(28, 20, 24, 20));
        brand.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label("M");

        icon.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #3b82f6, #9333ea);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-alignment: center;" +
            "-fx-min-width: 44px;" +
            "-fx-min-height: 44px;" +
            "-fx-background-radius: 22px;"
        );

        DropShadow glow = new DropShadow();
        glow.setColor(Color.web("#9333ea"));
        glow.setRadius(15);
        icon.setEffect(glow);

        Scale scale = new Scale(1, 1, 22, 22);
        icon.getTransforms().add(scale);

        icon.setOnMouseEntered(e -> {
            scale.setX(1.1);
            scale.setY(1.1);
        });

        icon.setOnMouseExited(e -> {
            scale.setX(1);
            scale.setY(1);
        });

        Label name = new Label("Mahira Comforts");
        Label tagline = new Label("");

        name.getStyleClass().add("title");
        tagline.getStyleClass().add("subtitle");

        brand.getChildren().addAll(icon, name, tagline);

        String today = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"));

        Label dateLabel = new Label("📅  " + today);
        dateLabel.setStyle("-fx-text-fill:#a0aec0;-fx-font-size:11px;-fx-padding:0 20 12 20;");

        VBox nav = new VBox(5);
        nav.setPadding(new Insets(4, 10, 14, 10));

        nav.getChildren().add(sectionLabel("MAIN"));
        nav.getChildren().add(navBtn("📊", "Dashboard", this::showOverview));
        nav.getChildren().add(navBtn("📈", "Revenue Chart", this::showRevenueChart));
        nav.getChildren().add(navBtn("📋", "Reports", this::showReports));
        nav.getChildren().add(navBtn("🔍", "Search", this::showSearch));
        nav.getChildren().add(notificationsBtn());

        nav.getChildren().add(sectionLabel("ROOMS & GUESTS"));
        nav.getChildren().add(navBtn("🛏️", "Rooms", this::showRooms));
        nav.getChildren().add(navBtn("➕", "New Booking", this::showBooking));
        nav.getChildren().add(navBtn("📅", "All Bookings", this::showList));

        nav.getChildren().add(sectionLabel("ACTIONS"));
        nav.getChildren().add(navBtn("🚪", "Check Out", this::showCheckout));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        occupancyLabel = new Label();
        occupancyLabel.setStyle("-fx-text-fill:#68d391;-fx-font-size:11px;-fx-padding:0 20 4 20;");

        refreshAll();

        Label footer = new Label("v1.0  •  Karnataka");
        footer.getStyleClass().add("subtitle");

        VBox footerBox = new VBox(4, occupancyLabel, footer);
        footerBox.setPadding(new Insets(0, 20, 16, 20));

        sidebar.getChildren().addAll(brand, dateLabel, nav, spacer, footerBox);
        return sidebar;
    }

    // ─────────────────────────────────────────────
    // NOTIFICATIONS BUTTON (FIXED)
    // ─────────────────────────────────────────────
    private Button notificationsBtn() {

        long todayCheckouts = service.getAllBookings().stream()
                .filter(c -> LocalDate.now().equals(c.getCheckOut()))
                .count();

        String label = todayCheckouts > 0
                ? "🔔  Notifications  🔴 " + todayCheckouts
                : "🔔  Notifications";

        Button b = new Button(label);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setPadding(new Insets(10));
        b.getStyleClass().add("button");

        b.setOnAction(e -> {
            setActive(b);
            showNotifications();
        });

        return b;
    }

    // ─────────────────────────────────────────────
    // NAV HELPERS
    // ─────────────────────────────────────────────
    private Label sectionLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("subtitle");
        l.setPadding(new Insets(14, 16, 4, 16));
        return l;
    }

    private Button navBtn(String emoji, String label, Runnable action) {
        Button b = new Button(emoji + "  " + label);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setPadding(new Insets(10));
        b.getStyleClass().add("button");
        b.setOnAction(e -> { setActive(b); action.run(); });
        return b;
    }

    private void setActive(Button btn) {
        if (activeBtn != null) activeBtn.getStyleClass().remove("button-active");
        btn.getStyleClass().add("button-active");
        activeBtn = btn;
    }

    private void show(Node node) {
        content.getChildren().setAll(node);
    }

    // ─────────────────────────────────────────────
    // SHOW METHODS
    // ─────────────────────────────────────────────
    private void showOverview() {
        if (overviewPanel == null) overviewPanel = new OverviewPanel(service);
        overviewPanel.refresh();
        show(overviewPanel);
    }

    private void showRooms() {
        if (roomPanel == null) roomPanel = new RoomPanel(service);
        roomPanel.refresh();
        show(roomPanel);
    }

    private void showBooking() {
        if (bookingPanel == null)
            bookingPanel = new BookingPanel(service, () -> {
                showList();
                refreshAll();
            });

        bookingPanel.refresh();
        show(bookingPanel);
    }

    private void showCheckout() {
        if (checkoutPanel == null) checkoutPanel = new CheckoutPanel(service);
        checkoutPanel.refresh();
        show(checkoutPanel);
        refreshAll();
    }

    private void showList() {
        if (listPanel == null) listPanel = new BookingsListPanel(service);
        listPanel.refresh();
        show(listPanel);
    }

    private void showReports() {
        if (reportsPanel == null) reportsPanel = new ReportsPanel(service);
        reportsPanel.refresh();
        show(reportsPanel);
    }

    private void showSearch() {
        if (searchPanel == null) searchPanel = new SearchPanel(service);
        searchPanel.refresh();
        show(searchPanel);
    }

    private void showRevenueChart() {
        show(new RevenueChartPanel(service));
    }

    private void showNotifications() {
        show(new NotificationsPanel(service)); 
    }
}