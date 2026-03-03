package com.Temrer.MyTrello.View.GUI.Components;

import com.Temrer.MyTrello.View.GUI.Events.CardDroppedEvent;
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

import java.io.Console;
import java.sql.SQLException;
import java.util.*;

public class ListCard extends Card{

    public Button addCardButton;
    private Map<Card, Integer> card2int;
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
        this.setOnDragDropped(this::onDragDropped);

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

    public void refresh(){
        List<Map<String, String>> items;
        try{
            items = StaticServices.cardService.getCardsForList(this.getCardId());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        this.content.getChildren().clear();
        for(Map<String, String> item : items){
            Card card = new Card(item.get("title"), Integer.parseInt(item.get("id")));
            this.content.getChildren().add(card);
        }
    }

    public void addCard(Card card, int position){
        card2int.put(card, card.getCardId());
        if (position == -1) {
            content.getChildren().add(card);
            return;
        }
        content.getChildren().add(position ,card);
    }

    private void onAddCard(MouseEvent mouseEvent){
        Card newCard = new Card("New Card");
        content.getChildren().add(newCard);
        newCard.title.requestFocus();
        newCard.title.setOnAction(this::createCardAction);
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

    private void createCardAction(ActionEvent actionEvent) {
        TextField cardTitle = (TextField)actionEvent.getSource();
        if (!handleDefaultTitle(cardTitle)) {
            content.requestFocus();
            System.out.println("Creating card");
            try {
                int id = StaticServices.cardService.addCard(this.getCardId(), cardTitle.getText(), "");
                ((Card)lastAddedElement).setId(id);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            cardTitle.setOnAction(this::onCardTitleAction);
        }
    }

    private void onDragDropped(DragEvent dragEvent) {
        if (!dragEvent.getDragboard().hasContent(CARD_DATA_FORMAT)) return;
        dragEvent.acceptTransferModes(TransferMode.MOVE);
        //check if it has any children
        if(content.getChildren().isEmpty()){};

        double x,y;
        x = dragEvent.getX();
        y = dragEvent.getY();

        Point2D scenePoint = localToScene(x, y);
        Point2D localPoint = content.sceneToLocal(scenePoint);

        Card HoveredCard = (Card) getItemAtPoint(localPoint);
        int targetIndex = 1;
        int originalListId;
        int cardPos;

        int cardId = (int) dragEvent.getDragboard().getContent(CARD_DATA_FORMAT);
        if (HoveredCard != null) {
            double HoveredCardHeight = HoveredCard.getHeight();
            double HoveredCardPositionInContent = content.sceneToLocal(HoveredCard.localToScene(0, 0)).getY();
            double MiddlePoint = HoveredCardPositionInContent + HoveredCardHeight / 2;
            int hoveredCardPosition;
            try {
                hoveredCardPosition = StaticServices.cardService.getPositionOfCard(HoveredCard.getCardId());
                originalListId = StaticServices.cardService.getListIdOfCard(cardId);
                cardPos = StaticServices.cardService.getPositionOfCard(cardId);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }

            targetIndex = hoveredCardPosition + (localPoint.getY() <= MiddlePoint ? 0 : 1);
            if(originalListId == this.getCardId() && hoveredCardPosition == 1) targetIndex = 1;
        }
        try {
            StaticServices.cardService.moveCard(
                    cardId,
                    this.getCardId(),
                    targetIndex);
        }catch (SQLException e) {
            throw new RuntimeException(e);
        }
        com.Temrer.MyTrello.models.Card newCardObj;
        try {
            newCardObj =  StaticServices.cardService.getCard(cardId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        Card newCard = new Card(newCardObj.title(), cardId);
        addCard(newCard, targetIndex-1);
        dragEvent.setDropCompleted(true);
        dragEvent.consume();
    }


    @Override
    protected void enableDrag(){
        // disable drag
    }

    @Override
    protected void onDragDone(DragEvent event){
        // disable drag
    }

    private void onDragOver(DragEvent dragEvent) {
        if (!dragEvent.getDragboard().hasContent(CARD_DATA_FORMAT)) return;
        dragEvent.acceptTransferModes(TransferMode.MOVE);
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
