package com.Temrer.MyTrello.View.GUI;
import com.Temrer.MyTrello.View.GUI.Components.ContentBox;
import com.Temrer.MyTrello.View.GUI.Events.FocusEvent;
import com.Temrer.MyTrello.models.Board;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainWindow extends VBox {
    public Pane header;
    public Pane footer;
    public MenuButton boardsMenu;
    public ContentBox contentBox;
    public StackPane stackPane;
    public Label currentBoard;
    private Region dimBackground;
    public Board currentBoardObject;


    public MainWindow(Boolean showHeader, Boolean showFooter) {
        super();
        if (showHeader) {
            setHeader(new HBox());
            HBox hHeader = (HBox) header;
        }
        // Main StackPane for layering
        stackPane = new StackPane();

        // --- Scrollable Content ---
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setId("content-scroll-pane");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        contentBox = new ContentBox(scrollPane, this::getCurrentBoard);
        contentBox.prefWidthProperty().bind(scrollPane.widthProperty());
        contentBox.prefHeightProperty().bind(scrollPane.heightProperty());
        scrollPane.viewportBoundsProperty().addListener(contentBox::handleResize);
        scrollPane.setContent(contentBox);
        contentBox.loadLists();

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
        this.boardsMenu = new MenuButton("Boards");
        this.currentBoard = new Label("No board selected");



        /* Create menu items */
        List<Map<String, String>> boards;
        try {
            boards = StaticServices.boardService.getAllBoards();
        } catch (SQLException e) {
            boards = new ArrayList<>();
        }

        if (!boards.isEmpty()) {
            var currentBoard = boards.getFirst();
            this.currentBoardObject = new Board(currentBoard.get("name"),
                    Integer.parseInt(currentBoard.get("id")));
            this.currentBoard.setText(this.currentBoardObject.getName());

        }

        List<MenuItem> menuItems = boards.stream().map(e -> {
            String name = e.get("name");
            MenuItem entry = new MenuItem(name);
            // set on action
            entry.setOnAction(event -> {
                this.currentBoardObject = new Board(name, Integer.parseInt(e.get("id")));
                this.currentBoard.setText(this.currentBoardObject.getName());
                contentBox.loadLists();
            });
            return entry;
        }).toList();
        boardsMenu.getItems().addAll(menuItems);

        header.getChildren().add(this.currentBoard);
        header.getChildren().add(this.boardsMenu);
        getChildren().add(header);
    }


    public Board getCurrentBoard(){
        return new Board(currentBoardObject.getName(), currentBoardObject.getID());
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
