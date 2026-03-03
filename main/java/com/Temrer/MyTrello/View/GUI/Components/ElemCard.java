package com.Temrer.MyTrello.View.GUI.Components;

import com.Temrer.MyTrello.View.GUI.StaticServices;
import javafx.beans.value.ObservableValue;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.WritableImage;
import javafx.scene.input.*;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import java.sql.SQLException;

public class ElemCard extends Card {

    private void init(){
        enableDrag();
        this.setOnDragDone(this::onDragDone);
        title.setOnKeyPressed(this::handleTitleUpdate);
    }

    public ElemCard(String titleT) {
        super(titleT);
        init();
    }

    public ElemCard(String titleT, int id) {
        super(titleT, id);
        init();
    }

    protected void enableDrag(){
        title.setOnDragDetected(event -> {
            // Do not drag if user is editing
            if(state != CardState.NORMAL)
                return;

            Dragboard db = this.startDragAndDrop(TransferMode.MOVE);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            WritableImage snapshot = this.snapshot(params, null);
            db.setDragView(snapshot);

            ClipboardContent content = new ClipboardContent();
            content.put(CARD_DATA_FORMAT, this.getCardId());
            db.setContent(content);

            event.consume();
        });
    }

    protected void onDragDone(DragEvent event){
        if(!event.getDragboard().hasContent(CARD_DATA_FORMAT)) return;
        if(event.getTransferMode() == TransferMode.MOVE){
            Pane parent = (Pane) this.getParent();
            if (parent != null) {
                parent.getChildren().remove(this);
            }
        }
    }

//    @Override
//    protected void titleFocusChanged(ObservableValue<? extends Boolean> observable,
//                                     Boolean wasFocused,
//                                     Boolean isNowFocused) {
//        super.titleFocusChanged(observable, wasFocused, isNowFocused);
//    }

    private void handleTitleUpdate(KeyEvent event) {
        if(event.getCode() == KeyCode.ENTER && state == CardState.EDITING_TITLE && title.isFocused()) {
            try {
                System.out.println("Enter pressed");
                com.Temrer.MyTrello.models.Card dbCard;
                try {
                    dbCard = StaticServices.cardService.getCard(this.getCardId());
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                String newTitle = title.getText();
                if (newTitle.equals(dbCard.title()) || newTitle.isEmpty()) {
                    title.setText(dbCard.title());
                } else {
                    try {
                        StaticServices.cardService.updateCard(this.getCardId(), newTitle, ""); // TODO: update with the actual description
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
            }finally {
                content.requestFocus();
            }
        }

    }
}
