package com.Temrer.MyTrello;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import com.Temrer.MyTrello.View.Components.ButtonComponent;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        Label label = new Label("Hello JavaFX!");
        ButtonComponent btn = new ButtonComponent("TestButton");

        // Create a layout and add both components
        VBox root = new VBox(10); // 10px spacing
        root.setAlignment(Pos.CENTER); // Center contents
        root.getChildren().addAll(label, btn);

        // Create scene using the layout as root
        Scene scene = new Scene(root, 400, 300);

        stage.setScene(scene);
        stage.setTitle("JavaFX Test");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}