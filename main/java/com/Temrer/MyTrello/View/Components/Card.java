package com.Temrer.MyTrello.View.Components;

import com.Temrer.MyTrello.View.Events.FocusEvent;
import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.collections.ListChangeListener;
import javafx.event.Event;
import javafx.geometry.Bounds;
import javafx.geometry.Orientation;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;

import com.Temrer.MyTrello.View.Utils.ComputeSize;

public class Card extends VBox {
    protected double childrenHeight;
    protected double maxWidth;
    protected boolean resizeQueued = false;

    public HBox header;
    public VBox content;
    public ScrollPane contentScroll;   // ← IMPORTANT
    public Region headerSeparator;
    public TextField title;
    public ContextMenu contextMenu;
    public HBox footer;

    public Card(String titleT) {
        super();
        this.getStyleClass().add("card");

        // Header
        title = new TextField(titleT);
        title.getStyleClass().add("card-title");

        header = new HBox(title);
        header.getStyleClass().add("card-header");
        HBox.setHgrow(title, Priority.ALWAYS);

        // Separator
        headerSeparator = new Region();
        headerSeparator.getStyleClass().add("card-separator");

        // Content VBox
        content = new VBox();
        content.setId("card-content");

        // Scrollable content
        contentScroll = new ScrollPane(content);
        contentScroll.getStyleClass().add("card-scroll");
        contentScroll.setFitToWidth(true);
        contentScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        contentScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        contentScroll.getContent().layoutBoundsProperty().addListener(this::queueChildrenResize);

        // Let scrollpane grow vertically
        contentScroll.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(contentScroll, Priority.ALWAYS);

        // Footer
        footer = new HBox();
        footer.getStyleClass().add("card-footer");

        getChildren().addAll(header, headerSeparator, contentScroll, footer);
        ComputeSize.registerNode(this);

    }

    public Card(String titleT, ContextMenu contextMenu) {
        this(titleT);
        this.contextMenu = contextMenu;
        this.addEventHandler(MouseEvent.MOUSE_CLICKED, this::onRightClick);
    }

    private void queueChildrenResize(ObservableValue<? extends Bounds> obs, Bounds oldV, Bounds newV) {
        if (resizeQueued) return; // Prevent duplicates in the same frame
        resizeQueued = true;

        Platform.runLater(() -> {
            resizeQueued = false;
            handleChildrenResize(obs,oldV,newV);
        });
    }

    private void onRightClick(MouseEvent mouseEvent) {
        if (contextMenu == null) return;

        if (mouseEvent.getButton() == MouseButton.SECONDARY) {
            Event.fireEvent(this, new FocusEvent(FocusEvent.FOCUS_ON, this));
            contextMenu.show(this, Side.RIGHT, 0, 0);
        } else {
            contextMenu.hide();
            Event.fireEvent(this, new FocusEvent(FocusEvent.FOCUS_CLEAR, this));
        }
    }

    public void handleChildrenResize(ObservableValue<? extends Bounds> obs, Bounds oldV, Bounds newV) {
        double availableScrollHeight = newV.getHeight();
//        ComputeSize.enforceSize(this, preferredHeight, Orientation.VERTICAL);
        System.out.println("PP2");
        System.out.println(availableScrollHeight);
        // ComputeSize.enforceSize(content, availableHeight, Orientation.VERTICAL);

    }
}
