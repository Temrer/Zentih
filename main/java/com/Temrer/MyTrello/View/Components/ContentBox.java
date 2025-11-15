package com.Temrer.MyTrello.View.Components;

import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;


public class ContentBox extends HBox {
    List<ListCard> lists;
    ButtonComponent btn;

    public ContentBox() {
        super(15);
        setId("content-box");
        lists = new ArrayList<>();
        btn   = new ButtonComponent("Add List");
        btn.setOnAction(this::onAddList);
        btn.getStyleClass().add("button");
        update();
    }

    public void createList(){
        ListContextMenu contextMenu = new ListContextMenu();
        ListCard list = new ListCard("NewList", contextMenu);
        getChildren().add(lists.size(), list);
        list.getStyleClass().add("shadow");
        this.lists.add(list);
    }

    private void onAddList(ActionEvent actionEvent) {
        createList();
    }

    public void update(){
        if (lists.isEmpty()){ // this means show button.
            getChildren().add(btn);
        }
    }
}
