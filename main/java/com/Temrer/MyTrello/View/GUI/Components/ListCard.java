package com.Temrer.MyTrello.View.GUI.Components;

import com.Temrer.MyTrello.View.GUI.Events.CardHoverEvent;
import com.Temrer.MyTrello.View.GUI.StaticServices;
import com.Temrer.MyTrello.View.GUI.Utils.ComputeSize;
import javafx.event.ActionEvent;
import javafx.geometry.Orientation;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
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
import org.luaj.vm2.ast.Stat;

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

        this.setOnDragOver(this::onDragOver);
        this.setOnDragExited((e) -> setDragGhostPosition(-1));
        this.setOnDragDropped(this::onDragDropped);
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

        int position = event.getPosition() + cardPosition;

        System.out.println(position);
        setDragGhostPosition(position);
    }

    public void onDragOver(DragEvent event) {
        if(!event.getDragboard().hasContent(CARD_DATA_FORMAT))return;

        event.acceptTransferModes(TransferMode.MOVE);
        if(!content.getChildren().isEmpty()) return;
        setDragGhostPosition(0);

        event.consume();
    }

    public void onDragDropped(DragEvent event) {
        if(!event.getDragboard().hasContent(CARD_DATA_FORMAT))return;

        event.setDropCompleted(true);
        event.consume();
        int cardId = (int) event.getDragboard().getContent(CARD_DATA_FORMAT);
        int listId;
        com.Temrer.MyTrello.models.Card card;
        try{
            card = StaticServices.cardService.getCard(cardId);
            listId = StaticServices.cardService.getListIdOfCard(cardId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        //use listId to tell it to remove card

        int newPosition = dragGhostPosition == -1 ? 0:dragGhostPosition;
        Card newCard = new Card(card.title(), card.getID());
        content.getChildren().add(newPosition, newCard);


        setDragGhostPosition(-1);
        System.out.println(getCardId());
    }


    public void setDragGhostPosition(int dragGhostPosition) {
        if (dragGhostPosition < -1 || dragGhostPosition > this.content.getChildren().size()) return;
        if (dragGhostPosition == this.dragGhostPosition) return;
        this.content.getChildren().remove(GhostCard);
        this.dragGhostPosition = dragGhostPosition;
        if (dragGhostPosition == -1) return;

        // Add ghost card
        this.content.getChildren().add(dragGhostPosition, GhostCard);

    }

    @Override
    protected void onRightClick(MouseEvent mouseEvent) {
        if (contextMenu == null) return;
    }
}
