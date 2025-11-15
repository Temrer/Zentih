package com.Temrer.MyTrello.View.Components;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

public class ListCard extends Card{

    public Button addCardButton;

    public ListCard(String titleT) {
        super(titleT);
        this.getStyleClass().add("list");
        addCardButton = new ButtonComponent("");
        addCardButton.getStyleClass().add("list-button");
        Label deleteLabel = new Label("Add Card");
        deleteLabel.setAlignment(Pos.CENTER_LEFT);
        HBox container = new HBox(deleteLabel);
        HBox.setHgrow(deleteLabel, Priority.ALWAYS);
        addCardButton.setGraphic(container);
        addCardButton.addEventHandler(MouseEvent.MOUSE_CLICKED, this::onAddCard);

        footer.getChildren().add(addCardButton);

        HBox.setHgrow(addCardButton, Priority.ALWAYS);
    }

    public ListCard(String titleT, ContextMenu contextMenu) {
        this(titleT);
        this.contextMenu = contextMenu;
        this.addEventHandler(MouseEvent.MOUSE_CLICKED, this::onRightClick);
    }

    private void onAddCard(MouseEvent mouseEvent){
        Card newCard = new Card("New Card");
        content.getChildren().add(newCard);
    }

    private void onRightClick(MouseEvent mouseEvent) {
        if (contextMenu == null) return;
    }
}
