package com.Temrer.MyTrello.View.GUI.Components;

import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;

public class ObjectCard extends Card {
    protected Label CardTitle;
    public ObjectCard(String titleT) {
        super(titleT);
    }

    public ObjectCard(String titleT, ContextMenu contextMenu) {
        super(titleT, contextMenu);
    }

    public void setTitle() {

    }
}
