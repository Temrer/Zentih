package com.Temrer.MyTrello.View.Components;

import com.Temrer.MyTrello.View.Utils.ComputeSize;
import javafx.beans.Observable;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.geometry.Bounds;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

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
            double newSize = ComputeSize.computeSize(list, availableHeight, Orientation.VERTICAL);
            ComputeSize.enforceSize(list, newSize, Orientation.VERTICAL);
        }
    }

    public void createList(){
        ListContextMenu contextMenu = new ListContextMenu();
        ListCard list = new ListCard("NewList", contextMenu);
        layout();


        double availableHeight = contentScroll.getViewportBounds().getHeight() - getPadding().getTop() - getPadding().getBottom();
        double newSize = ComputeSize.computeSize(list, availableHeight, Orientation.VERTICAL);
        ComputeSize.enforceSize(list, newSize, Orientation.VERTICAL);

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
