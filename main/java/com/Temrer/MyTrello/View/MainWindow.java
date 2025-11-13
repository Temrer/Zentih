package com.Temrer.MyTrello.View;
import com.Temrer.MyTrello.View.Components.Card;
import com.Temrer.MyTrello.View.Components.ContentBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

public class MainWindow extends VBox {
    public Pane header;
    public Pane footer;
    public ContentBox contentBox;

    public MainWindow(Boolean showHeader, Boolean showFooter) {
        super();
        if (showHeader) {
            setHeader(new HBox());
            HBox hHeader = (HBox) header;
        }
        ContentBox contentBox = new ContentBox();
        Rectangle clip = new Rectangle();
        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setId("content-scroll-pane");
        scrollPane.setClip(clip);
        clip.widthProperty().bind(scrollPane.widthProperty());
        clip.heightProperty().bind(scrollPane.heightProperty());
        getChildren().add(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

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

}
