package com.Temrer.MyTrello.View.GUI.Events;


import javafx.event.Event;
import javafx.event.EventType;
import javafx.scene.Node;

public class FocusEvent extends Event {
    public static final EventType<FocusEvent> FOCUS_ON =
            new EventType<>(Event.ANY, "FOCUS_ON");
    public static final EventType<FocusEvent> FOCUS_CLEAR =
            new EventType<>(Event.ANY, "FOCUS_CLEAR");

    private final Node target;

    public FocusEvent(EventType<? extends Event> type, Node target) {
        super(type);
        this.target = target;
    }

    public Node getTargetNode() {
        return target;
    }
}

