package com.Temrer.MyTrello.View.GUI.Components;

import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;

public class ListContextMenu extends ContextMenu {
    public MenuItem delete;
    public ListContextMenu() {
        super();
        delete = new MenuItem("Delete");
        delete.setOnAction(event -> System.out.println("Delete"));
        getItems().addAll(delete);
    }

}
