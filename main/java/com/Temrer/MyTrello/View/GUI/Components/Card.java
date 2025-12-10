package com.Temrer.MyTrello.View.GUI.Components;

import com.Temrer.MyTrello.View.GUI.Events.FocusEvent;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.event.Event;
import javafx.geometry.Orientation;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;

import com.Temrer.MyTrello.View.GUI.Utils.ComputeSize;

public class Card extends VBox {
    protected double childrenHeight;
    protected double parentHeight = Double.MAX_VALUE;
    protected double maxWidth;
    protected boolean resizeQueued = false;
    protected boolean firstDraw = true;
    protected Node lastAddedElement;
    protected StackPane promptWrapper;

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
        title = new TextField();
        title.setPromptText(titleT);
        title.getStyleClass().add("card-title");

//        promptWrapper = new StackPane();
//        Label prompt = new Label(titleT);


        header = new HBox(title);
        header.getStyleClass().add("card-header");
        HBox.setHgrow(title, Priority.ALWAYS);

        // Separator
        headerSeparator = new Region();
        headerSeparator.getStyleClass().add("card-separator");

        // Content VBox
        content = new VBox(10);
        content.getStyleClass().add("card-content");

        // Scrollable content
        contentScroll = new ScrollPane(content);
        contentScroll.getStyleClass().add("card-scroll");
        contentScroll.setFitToWidth(true);
        contentScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        contentScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
        contentScroll.setMinHeight(0);

        addChildrenChangeListener();

        // Let scrollpane grow vertically
        contentScroll.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(contentScroll, Priority.ALWAYS);

        // Footer
        footer = new HBox();
        footer.getStyleClass().add("card-footer");

        getChildren().addAll(header, headerSeparator, contentScroll, footer);
        double size = calculateCardSize();
        setMinHeight(size);
//        ComputeSize.registerNode(this);

    }

    public Card(String titleT, ContextMenu contextMenu) {
        this(titleT);
        this.contextMenu = contextMenu;
        this.addEventHandler(MouseEvent.MOUSE_CLICKED, this::onRightClick);
    }

    public void setParentHeight(double height) {
        parentHeight = height;
    }

    protected void addChildrenChangeListener(){
        // ensure future listening
        content.getChildren().addListener((ListChangeListener<Node>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (Node child : change.getAddedSubList()) {
                        attachChildResizeListener(child);
                    }
                }
            }
        });

        // ensure listening on current nodes
        for (Node child : content.getChildren()) {
            attachChildResizeListener(child);
        }
    }

    protected void attachChildResizeListener(Node child) {
        child.layoutBoundsProperty().addListener((obs, oldV, newV) -> {
            queueChildrenResize();
        });
    }

    protected void queueChildrenResize() {
        if (resizeQueued) return; // Prevent duplicates in the same frame
        resizeQueued = true;

        Platform.runLater(() -> {
            resizeQueued = false;
            childrenResized();
        });
    }

    protected double calculateCardSize(){
        double cardContentHeight = this.getChildren().stream()
                .filter(node -> !(node instanceof ScrollPane))
                .mapToDouble(n -> ((Region)n).getHeight())
                .sum();

        return cardContentHeight + childrenHeight + this.getPadding().getTop() + this.getPadding().getBottom()+2;
    }

    protected double getNodeHeight(Node n) {
        double h = n.getLayoutBounds().getHeight();

        // If the node has not been laid out yet, this returns 0 → fallback to prefHeight
        return (h > 0) ? h : n.prefHeight(-1);
    }


    public void handleResize() {
        double cardHeight = calculateCardSize();
        double availableHeight = Math.min(cardHeight, parentHeight);
        double height = ComputeSize.computeSize(this, availableHeight, Orientation.VERTICAL);
        System.out.println(height);
        ComputeSize.enforceSize(this, height, Orientation.VERTICAL);

        if (height < 3) Platform.runLater(this::handleResize);
    }

    protected void onRightClick(MouseEvent mouseEvent) {
        if (contextMenu == null) return;

        if (mouseEvent.getButton() == MouseButton.SECONDARY) {
            Event.fireEvent(this, new FocusEvent(FocusEvent.FOCUS_ON, this));
            contextMenu.show(this, Side.RIGHT, 0, 0);
        } else {
            contextMenu.hide();
            Event.fireEvent(this, new FocusEvent(FocusEvent.FOCUS_CLEAR, this));
        }
    }

    protected void childrenResized() {
        int count = content.getChildren().size();
        double spacing = content.getSpacing();

        double childrenHeights = content.getChildren().stream()
                .mapToDouble(n -> n.getLayoutBounds().getHeight())
                .sum();

        double totalSpacing = (count > 1) ? (count - 1) * spacing : 0;

        double totalHeight = childrenHeights + totalSpacing;

        System.out.println("Child size changed, total height = " + totalHeight);
        childrenHeight = totalHeight;
        handleResize();
    }

}
