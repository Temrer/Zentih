package com.Temrer.MyTrello.View.GUI.Components;

import com.Temrer.MyTrello.View.GUI.Events.CardHoverEvent;
import com.Temrer.MyTrello.View.GUI.StaticServices;
import com.Temrer.MyTrello.View.GUI.Utils.ComputeSize;
import javafx.event.ActionEvent;
import javafx.geometry.Orientation;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.DragEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.sql.SQLException;
import java.util.*;

public class ListCard extends Card{

    public Button addCardButton;
    private Map<Card, Integer> card2int;
    private int dragGhostPosition = -1;
    private Pane GhostCard;

    private void init() {
        GhostCard = new Pane();
        GhostCard.getStyleClass().add("ghost-card");

        this.card2int = new HashMap<>();
        this.getStyleClass().add("list");
        addCardButton = new ButtonComponent("");
        addCardButton.getStyleClass().add("list-button");
        Label addCardLabel = new Label("Add Card");
        addCardLabel.setAlignment(Pos.CENTER_LEFT);
        HBox container = new HBox(addCardLabel);
        HBox.setHgrow(addCardLabel, Priority.ALWAYS);
        addCardButton.setGraphic(container);
        addCardButton.addEventHandler(MouseEvent.MOUSE_CLICKED, this::onAddCard);

        footer.getChildren().add(addCardButton);
        HBox.setHgrow(addCardButton, Priority.ALWAYS);


        double height = calculateCardSize();
        ComputeSize.registerNode((Region) contentScroll.getContent());

        setMinHeight(height);
        ComputeSize.enforceSize(this, height, Orientation.VERTICAL);

        this.addEventHandler(CardHoverEvent.CARD_HOVER, this::handleCardHover );
    }
    public ListCard(String titleT) {
        super(titleT);
        init();
    }

    private void setContextMenu(ContextMenu contextMenu) {
        this.contextMenu = contextMenu;
        this.addEventHandler(MouseEvent.MOUSE_CLICKED, this::onRightClick);
    }

    public ListCard(String titleT, ContextMenu contextMenu) {
        super(titleT);
        init();
        setContextMenu(contextMenu);
    }
    public ListCard(String titleT, int id, ContextMenu contextMenu) {
        super(titleT, id);
        init();
        setContextMenu(contextMenu);
    }

    public void addCard(Card card){
        card2int.put(card, card.getCardId());
        content.getChildren().add(card);
    }

    private void onAddCard(MouseEvent mouseEvent){
        Card newCard = new Card("New Card");
        content.getChildren().add(newCard);
        newCard.title.requestFocus();
        newCard.title.setOnAction(this::onCardTitleAction);
        this.lastAddedElement = newCard;
    }


    public void handleMouseClick(MouseEvent mouseEvent) {
            if (lastAddedElement == null) return;
            TextField target = ((Card)lastAddedElement).title;

            // Convert mouse coords to the same coordinate space as the TextField
            Point2D p = target.sceneToLocal(mouseEvent.getSceneX(), mouseEvent.getSceneY());

            boolean inside = target.contains(p);

            if (!inside) {
                handleDefaultTitle(target);
            }
    }

    /**
     * Handles canceling of create card operation
     * @param cardTitle the TextField which is checked of defaultValues
     * @return true if the code was default, false otherwise
     */
    private boolean handleDefaultTitle(TextField  cardTitle){
        if (!cardTitle.getText().equals("New Card") & !cardTitle.getText().isEmpty()) return false;
        content.getChildren().removeLast();
        contentScroll.setContent(content);
        childrenResized();
        handleResize();
        lastAddedElement = null;
        return true;
    }

    private void onCardTitleAction(ActionEvent actionEvent) {
        TextField cardTitle = (TextField)actionEvent.getSource();
        if ( !handleDefaultTitle(cardTitle) ) {
            content.requestFocus();
        }
    }
    private void handleCardHover(CardHoverEvent event) {
        int listId;
        int cardPosition;
        try {
            listId = StaticServices.cardService.getListIdOfCard(event.getCardId());
            cardPosition = StaticServices.cardService.getPositionOfCard(event.getCardId());
        } catch (SQLException e) {
            return;
        }


        int dbPosition = event.getPosition() + cardPosition;

        System.out.println(this.content.getChildren());

        System.out.printf("Position %s%n", cardPosition);
        System.out.printf("Target %s%n", dbPosition);
    }

    private void onDragDetected(MouseEvent mouseEvent) {

    }

    @Override
    protected void onRightClick(MouseEvent mouseEvent) {
        if (contextMenu == null) return;
    }

    @Override
    public String toString() {
        return "ListCard{" + getCardId()+"}";
    }
}
