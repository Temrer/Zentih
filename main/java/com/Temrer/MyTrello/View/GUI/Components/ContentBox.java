package com.Temrer.MyTrello.View.GUI.Components;

import com.Temrer.MyTrello.View.GUI.StaticServices;
import com.Temrer.MyTrello.models.Board;
import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.geometry.Bounds;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

import java.sql.SQLException;
import java.util.*;
import java.util.function.Supplier;


public class ContentBox extends HBox {
    protected ScrollPane contentScroll;
    List<ListCard> lists;
    Map<ListCard, Integer> list2int;
    ButtonComponent btn;
    Supplier<Board> getCurrentBoard;

    public ContentBox(ScrollPane parentScroll, Supplier<Board> getCurrentBoard) {
        super(15);
        this.list2int = new HashMap<>();
        this.getCurrentBoard = getCurrentBoard;
        contentScroll = parentScroll;
        setId("content-box");
        lists = new ArrayList<>();
        btn   = new ButtonComponent("Add List");
        btn.setOnAction(this::onAddList);
        btn.getStyleClass().add("button");
        update();
    }

    public void handleResize(ObservableValue<? extends Bounds> obs, Bounds oldV, Bounds newV) {
        for (ListCard list : lists) {
            double height = newV.getHeight();
            double availableHeight = height - getPadding().getTop() - getPadding().getBottom();
            list.setParentHeight(availableHeight);
            list.handleResize();
        }
    }

    public void createList(){
        Scene scene = this.getScene();
        ListContextMenu contextMenu = new ListContextMenu();
        ListCard list = new ListCard("NewList", contextMenu);
        list.title.setOnAction(this::onTitleAction);
        layout();
        Platform.runLater(list::handleResize);
        scene.addEventFilter(MouseEvent.MOUSE_CLICKED, list::handleMouseClick);




        getChildren().add(lists.size(), list);
        list.title.requestFocus();
        list.getStyleClass().add("shadow");
        this.lists.add(list);
    }

    protected void onAddList(ActionEvent actionEvent) {
        createList();
    }

    protected void onTitleAction(ActionEvent actionEvent) {
        this.requestFocus();
    }

    public void loadLists(){
        this.lists.clear();
        this.getChildren().clear();
        // Get BoardId
        int boardId = getCurrentBoard.get().id();


        /* Create List Objects */
        List<Map<String, String>> lists;
        try {
            lists = StaticServices.listService.getListsForBoard(boardId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        List<ListCard> listCards = lists.stream()
                .map(list -> new ListCard(list.get("name"), Integer.parseInt(list.get("id")), new ListContextMenu())).toList();
        for(int i=0; i<listCards.size(); i++){
            ListCard list = listCards.get(i);
            int listId = Integer.parseInt(lists.get(i).get("id"));
            list2int.put(list, listId);

            list.title.setOnAction(this::onTitleAction);
            layout();
            Platform.runLater(list::handleResize);
            this.getChildren().add(list);
            this.lists.add(list);
            StaticServices.uiService.addList(list);
        }



        /* Populate Lists with Cards */
        for(int i = 0; i < listCards.size(); i++){
            ListCard listCard = listCards.get(i);
            List<Map<String, String>> cards;
            try {
                List<Integer> listIds = lists.stream().map(list -> Integer.parseInt(list.get("id"))).toList();
                cards = StaticServices.cardService.getCardsForList(listIds.get(i)).stream().sorted(
                        Comparator.comparing((first) ->
                                Integer.parseInt(first.get("position")
                                ))
                ).toList();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            cards.forEach(card -> {
                ElemCard cardVisual = new ElemCard(
                        card.get("title"),
                        Integer.parseInt(card.get("id"))
                );
                listCard.addCard(cardVisual, -1);
            });
        }


    }

    public void update(){
        if (lists.isEmpty()){ // this means show button.
            getChildren().add(btn);
        }
    }
}
