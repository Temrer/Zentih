package com.Temrer.MyTrello.View.GUI.Components;

import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.geometry.Bounds;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

import java.util.ArrayList;
import java.util.List;


public class ContentBox extends HBox {
    private final ScrollPane contentScroll;
    List<ListCard> lists;
    ButtonComponent btn;

    public ContentBox(ScrollPane parentScroll) {
        contentScroll = parentScroll;
        super(15);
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

    private void onAddList(ActionEvent actionEvent) {
        createList();
    }

    private void onTitleAction(ActionEvent actionEvent) {
        this.requestFocus();
    }

    public void update(){
        if (lists.isEmpty()){ // this means show button.
            getChildren().add(btn);
        }
    }
}
