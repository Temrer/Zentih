package com.Temrer.MyTrello.View.Components;

import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import javax.swing.text.ParagraphView;


public class Card extends VBox {
    public HBox header;
    public VBox content;
    public Region headerSeparator;
    public TextField title;

    public Card(String titleT) {
        super();
        this.getStyleClass().add("card");
        title =new TextField(titleT);
        title.getStyleClass().add("card-title");
        headerSeparator = new Region();
        headerSeparator.getStyleClass().add("card-separator");


        header = new HBox();
        header.getStyleClass().add("card-header");
        header.getChildren().add(title);
        HBox.setHgrow(title, Priority.ALWAYS);

        content = new VBox();
        content.setId("card-content");
        getChildren().addAll(header, headerSeparator, content);
        VBox.setVgrow(this, Priority.ALWAYS);
    }
}
