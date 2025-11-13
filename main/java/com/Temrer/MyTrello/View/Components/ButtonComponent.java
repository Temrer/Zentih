package com.Temrer.MyTrello.View.Components;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

public class ButtonComponent extends Button {
    private ImageView prefixView;
    private ImageView suffixView;
    private final HBox contentBox;
    private String textContent;

    public ButtonComponent(String text) {
        super();
        this.contentBox = new HBox(5);
        contentBox.setAlignment(Pos.CENTER);

        setTextContent(text);
        setGraphic(contentBox);
    }

    public ButtonComponent(Image prefix, String text, Image suffix) {
        super();
        this.contentBox = new HBox(5);
        contentBox.setAlignment(Pos.CENTER);

        if (prefix != null) setPrefix(prefix);
        if (suffix != null) setSuffix(suffix);
        setTextContent(text);
        setGraphic(contentBox);
    }

    public void setPrefix(Image image) {
        if (image != null) {
            if (prefixView == null) prefixView = new ImageView();
            prefixView.setImage(image);
        } else {
            prefixView = null;
        }
        updateContent();
    }

    public void setSuffix(Image image) {
        if (image != null) {
            if (suffixView == null) suffixView = new ImageView();
            suffixView.setImage(image);
        } else {
            suffixView = null;
        }
        updateContent();
    }

    public void setTextContent(String text) {
        this.textContent = text;
        updateContent();
    }

    private void updateContent() {
        contentBox.getChildren().clear();

        if (prefixView != null) contentBox.getChildren().add(prefixView);

        Label textLabel = new Label(textContent);
        contentBox.getChildren().add(textLabel);

        if (suffixView != null) contentBox.getChildren().add(suffixView);
    }
}
