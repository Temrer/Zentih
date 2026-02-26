package com.Temrer.MyTrello.View.GUI.Components;

import com.Temrer.MyTrello.View.GUI.Events.CardHoverEvent;
import com.Temrer.MyTrello.View.GUI.Events.FocusEvent;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.event.Event;
import javafx.geometry.Orientation;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.WritableImage;
import javafx.scene.input.*;
import javafx.scene.layout.*;

import com.Temrer.MyTrello.View.GUI.Utils.ComputeSize;
import javafx.scene.paint.Color;

public class Card extends VBox {
    protected double childrenHeight;
    protected double parentHeight = Double.MAX_VALUE;
    protected double maxWidth;
    protected boolean resizeQueued = false;
    protected boolean firstDraw = true;
    protected Node lastAddedElement;
    protected StackPane promptWrapper;
    protected boolean editing = false;
    public static final DataFormat CARD_DATA_FORMAT = new DataFormat("application/x-my-trello-card");

    public HBox header;
    public VBox content;
    public ScrollPane contentScroll;   // ← IMPORTANT
    public Region headerSeparator;
    public TextField title;
    public ContextMenu contextMenu;
    public HBox footer;

    private int id;

    public Card(String titleT) {
        super();
        this.getStyleClass().add("card");

        // Header
        title = new TextField();
        title.setPromptText(titleT);
        title.setText(titleT);
        title.getStyleClass().add("card-title");
        title.setEditable(false);

        title.setOnMouseClicked(event -> {
            System.out.println("Clicked");
            System.out.println(event.getClickCount());
            System.out.println(title.isEditable());
            if (event.getClickCount() == 2) {
                title.setEditable(true);
                title.selectAll(); // Quality of Life: Select text for easy replacement
                if (!title.getStyleClass().contains("selected")) {
                    title.getStyleClass().add("selected");
                }
            }
        });

        title.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused) {
                title.setEditable(false);
                title.getStyleClass().remove("selected");
            }
        });
        title.setOnAction(event -> {
            title.setEditable(false);
            title.getStyleClass().remove("selected");
            // Move focus to parent so the "Focus Loss" listener fires or UI updates
            title.getScene().getRoot().requestFocus();
        });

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
        title.applyCss();
        enableDrag();
//        ComputeSize.registerNode(this);
        this.setOnDragOver(this::cardHovering);
        this.setOnDragDone(this::onDragDone);
    }

    public Card(String titleT, ContextMenu contextMenu) {
        this(titleT);
        this.contextMenu = contextMenu;
        this.addEventHandler(MouseEvent.MOUSE_CLICKED, this::onRightClick);
    }

    /* Id Constructor Overloaders*/
    public Card(String titleT, ContextMenu contextMenu, int id) {
        this(titleT, contextMenu);
        this.id = id;
    }

    public Card(String titleT, int id) {
        this(titleT);
        this.id = id;
    }

    public int getCardId() {return id;}

    public void setParentHeight(double height) {
        parentHeight = height;
    }

    protected void addChildrenChangeListener(){
        // ensure future listening
        content.getChildren().addListener((ListChangeListener<Node>) change -> {
            while (change.next()) {
                boolean needsResize = false;

                if (change.wasAdded()) {
                    for (Node child : change.getAddedSubList()) {
                        attachChildResizeListener(child);
                    }
                    needsResize = true;
                }

                // ADD THIS BLOCK
                if (change.wasRemoved()) {
                    needsResize = true;
                }

                if (needsResize) {
                    queueChildrenResize();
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

    private void enableDrag(){
        title.setOnDragDetected(event -> {
            // Do not drag if user is editing
            if(editing)
                return;

            Dragboard db = this.startDragAndDrop(TransferMode.MOVE);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            WritableImage snapshot = this.snapshot(params, null);
            db.setDragView(snapshot);

            ClipboardContent content = new ClipboardContent();
            content.put(CARD_DATA_FORMAT, id);
            db.setContent(content);

            event.consume();
        });
    }

    private void enableDrag1() {
        // We attach the listener to the 'title' specifically because it fills the header
        title.setOnDragDetected(event -> {
            // CRITICAL: Do not start dragging if the user is editing the text
            if (title.isEditable()) {
                return;
            }

            // 1. Initialize Drag & Drop
            // TransferMode.MOVE indicates we intend to move the object, not copy it
            Dragboard db = this.startDragAndDrop(TransferMode.MOVE);

            // 2. Create the "Ghost" image
            // We snapshot the whole Card (this), not just the title
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            WritableImage snapshot = this.snapshot(params, null);
            db.setDragView(snapshot);

            // Optional: Offset the image so the cursor is in the center
            db.setDragViewOffsetX(snapshot.getWidth() / 2);
            db.setDragViewOffsetY(20);

            // 3. Store Data
            // We put a reference string or ID into the clipboard.
            // In a real app, you might pass the Card's unique UUID here.
            ClipboardContent content = new ClipboardContent();
            content.put(CARD_DATA_FORMAT, id);
            db.setContent(content);

            // 4. Make the card invisible and non-interactive immediately
            Pane parent = (Pane) this.getParent();
            if (parent != null) {
                parent.getChildren().remove(this);
            }

            event.consume();
        });

        // 5. Handle Drag Completion
        this.setOnDragDone(event -> {
            // Reset Opacity (whether drop succeeded or failed)
            this.setOpacity(1.0);

            if (event.getTransferMode() == TransferMode.MOVE) {
                // The drop was successful!
                // The Drop Target (the Column) usually handles moving the node,
                // but if you need to do specific cleanup, do it here.
            }
        });
    }

    private void onDragDone(DragEvent event) {
        if (!event.getDragboard().hasContent(CARD_DATA_FORMAT)) return;
        if (event.getTransferMode() == TransferMode.MOVE) {

            // Remove this card from its parent (the old list)
            if (this.getParent() instanceof Pane) {
                ((Pane) this.getParent()).getChildren().remove(this);
            }
        }

        // Always reset opacity (in case you changed it during drag)
        if (this.getParent() instanceof ListCard)
            ((ListCard)this.getParent()).handleResize();
        this.setOpacity(1.0);
        event.consume();
    }

    protected void cardHovering(DragEvent event) {
        if(!event.getDragboard().hasContent(CARD_DATA_FORMAT))return;
        int CardId = (int) event.getDragboard().getContent(CARD_DATA_FORMAT);
        if (CardId == this.id) return;

        double mouseY = event.getY();
        double cardHeight = this.getHeight();
        double middle = cardHeight / 2;
        double y = mouseY - middle;

        event.consume();
        System.out.println(y <= 0);
        CardHoverEvent newEvent = new CardHoverEvent(this.id, y <= 0);
        this.fireEvent(newEvent);
    }

    public String toString(){
        return "Card "+getCardId();
    }
}
