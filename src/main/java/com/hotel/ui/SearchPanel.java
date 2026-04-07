package com.hotel.ui;

import com.hotel.model.Customer;
import com.hotel.service.HotelService;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.List;

public class SearchPanel extends VBox {

    private final HotelService service;

    public SearchPanel(HotelService service) {
        this.service = service;

        setSpacing(15);
        setPadding(new Insets(20));

        refresh(); // IMPORTANT
    }

    public void refresh() {
        getChildren().clear();

        Label title = new Label("Search Customer");

        TextField searchField = new TextField();
        searchField.setPromptText("Enter customer name");

        Button searchBtn = new Button("Search");

        ListView<String> resultList = new ListView<>();

        searchBtn.setOnAction(e -> {
            String name = searchField.getText().trim();

            if (name.isEmpty()) {
                showAlert("Please enter a name");
                return;
            }

            List<Customer> results = service.searchCustomerByName(name);

            resultList.getItems().clear();

            if (results.isEmpty()) {
                resultList.getItems().add("No customers found");
            } else {
                for (Customer c : results) {
                    resultList.getItems().add(
                        c.getName() + " - Room " + c.getRoomNumber()
                    );
                }
            }
        });

        getChildren().addAll(title, searchField, searchBtn, resultList);
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setContentText(msg);
        alert.show();
    }
}
