
package com.hotel;

import com.hotel.service.HotelService;
import com.hotel.ui.Dashboard;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        HotelService service = new HotelService();
        Dashboard dashboard = new Dashboard(service);

        Scene scene = new Scene(dashboard, 1100, 720);

        // ✅ SAFE & RELIABLE CSS LOADING
        try {
            String css = getClass()
                    .getClassLoader()
                    .getResource("styles.css")
                    .toExternalForm();

            scene.getStylesheets().add(css);

            // ✅ DEBUG (remove later)
            System.out.println("CSS Loaded: " + css);

        } catch (Exception e) {
            System.out.println("CSS NOT LOADED ❌");
            e.printStackTrace();
        }

        stage.setTitle("Grand Horizon Hotel Management System");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
