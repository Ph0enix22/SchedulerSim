package com.schedulersim.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/com/schedulersim/ui/MainView.fxml"));
        Scene scene = new Scene(loader.load(), 1000, 720);
        scene.getStylesheets().add(
            getClass().getResource("/com/schedulersim/ui/style.css").toExternalForm());

        primaryStage.setTitle("SchedulerSim ~ CPU Scheduling Simulator");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(640);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
