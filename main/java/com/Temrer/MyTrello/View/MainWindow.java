package com.Temrer.MyTrello.View;
import com.Temrer.MyTrello.View.Components.Card;
import com.Temrer.MyTrello.View.Components.ContentBox;
import com.Temrer.MyTrello.View.Events.FocusEvent;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.event.EventType;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;

public class MainWindow extends VBox {
    public Pane header;
    public Pane footer;
    public ContentBox contentBox;
    public StackPane stackPane;
    private Region dimBackground;


    public MainWindow(Boolean showHeader, Boolean showFooter) {
        super();
        if (showHeader) {
            setHeader(new HBox());
            HBox hHeader = (HBox) header;
        }
        // Main StackPane for layering
        stackPane = new StackPane();

        // --- Scrollable Content ---
        contentBox = new ContentBox();
        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setId("content-scroll-pane");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        // --- Dim Overlay ---
        dimBackground = new Region();
        dimBackground.getStyleClass().add("dim-background");
        dimBackground.setVisible(false); // start hidden
        dimBackground.setMouseTransparent(false); // block clicks
        dimBackground.prefWidthProperty().bind(stackPane.widthProperty());
        dimBackground.prefHeightProperty().bind(stackPane.heightProperty());

        // --- Add in correct order ---
        stackPane.getChildren().addAll(scrollPane,dimBackground );
        this.addEventHandler(FocusEvent.FOCUS_ON, this::onFocusChanged);
        this.addEventHandler(FocusEvent.FOCUS_CLEAR, this::onFocusChanged);

        this.getChildren().add(stackPane);
        VBox.setVgrow(stackPane, Priority.ALWAYS);
        if (showFooter) {
            setFooter(new Pane());
        }
    }



    public void setHeader(Pane header) {
        this.header = header;
        header.setId("header");
        getChildren().add(header);
    }

    public void setFooter(Pane footer) {
        this.footer = footer;
        footer.setId("footer");
        getChildren().add(footer);
    }

    private void onFocusChanged(FocusEvent event) {
//        dimBackground.setVisible(event.getEventType() == FocusEvent.FOCUS_ON);
    }
}
