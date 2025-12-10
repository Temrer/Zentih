package com.Temrer.MyTrello;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import com.Temrer.MyTrello.Themes.Theme;
import com.Temrer.MyTrello.Themes.ThemeManager;
import com.Temrer.MyTrello.View.GUI.Components.ButtonComponent;
import com.Temrer.MyTrello.View.GUI.MainWindow;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.SQLException;

public class GUI extends Application {
    private Connection database;

    @Override
    public void start(Stage stage) {
        Label label = new Label("Hello JavaFX!");
        ButtonComponent btn = new ButtonComponent("TestButton");
        btn.getStyleClass().add("button-variant");
        MainWindow root = new MainWindow(true, true);
        root.setId("root");
        root.header.getChildren().add(label);
        root.header.getChildren().add(btn);



        // Create scene using the layout as root
        Scene scene = new Scene(root);


        ThemeManager.applyTheme(scene, Theme.LIGHT);
        stage.setMinWidth(600);
        stage.setMinHeight(300);
        stage.setScene(scene);
        stage.setTitle("Organiser");
        stage.show();

        try {
            backend();
            System.out.println("Connected to database");
        }catch (SQLException e){
            System.out.println("Error connecting to database");
            System.out.println(e);
        }
    }

    private void backend() throws SQLException {

    }

    static void main(String[] args) {
        launch(args);
    }
}