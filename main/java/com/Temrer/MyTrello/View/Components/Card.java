package com.Temrer.MyTrello.View.Components;

import com.Temrer.MyTrello.View.Events.FocusEvent;
import javafx.event.Event;
import javafx.geometry.Side;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;

public class Card extends VBox {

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
        contentScroll.setFitToWidth(true);
        contentScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        contentScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        // Let scrollpane grow vertically
        contentScroll.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(contentScroll, Priority.ALWAYS);

        // Footer
        footer = new HBox();
        footer.getStyleClass().add("card-footer");

        getChildren().addAll(header, headerSeparator, contentScroll, footer);

        // 🔥 IMPORTANT: dynamic growth logic
        this.heightProperty().addListener((obs, oldVal, newVal) -> adjustScrollPaneHeight());
        content.heightProperty().addListener((obs, oldVal, newVal) -> adjustScrollPaneHeight());
    }

    public Card(String titleT, ContextMenu contextMenu) {
        this(titleT);
        this.contextMenu = contextMenu;
        this.addEventHandler(MouseEvent.MOUSE_CLICKED, this::onRightClick);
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

    private void adjustScrollPaneHeight() {
        if (getParent() == null) return;

        Region parent = (Region) getParent();

        double headerHeight = header.getBoundsInParent().getHeight()
                + headerSeparator.getBoundsInParent().getHeight();
        double footerHeight = footer.getBoundsInParent().getHeight();

        double maxHeight = parent.getBoundsInParent().getHeight();
        double maxAvailable = maxHeight - headerHeight - footerHeight;

        if (maxAvailable < 0) maxAvailable = 0;

        double contentHeight = content.getBoundsInParent().getHeight();

        if (contentHeight <= maxAvailable) {
            // Content fits → grow freely, no scrollbars
            contentScroll.setFitToHeight(true);
            contentScroll.setPrefViewportHeight(contentHeight);
        } else {
            // Content taller → scrollpane clamps to max area
            contentScroll.setFitToHeight(false);
            contentScroll.setPrefViewportHeight(maxAvailable);
        }
    }

}
