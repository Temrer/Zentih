package com.Temrer.MyTrello.View.GUI.Events;

import javafx.event.Event;
import javafx.event.EventType;

public class CardEditEvent extends Event {
    public static final EventType<CardEditEvent> CARD_CREATED =
            new EventType<>(Event.ANY, "CARD_CREATED");
    public static final EventType<CardEditEvent> EDIT_CANCELLED =
            new EventType<>(Event.ANY, "EDIT_CANCELLED");
    public static final EventType<CardEditEvent> CARD_DELETED =
            new EventType<>(Event.ANY, "CARD_DELETED");

    private final int cardId;

    public CardEditEvent(int cardId, EventType<? extends Event> type){
        super(type);
        this.cardId = cardId;
    }

    public int getCardId() {
        return cardId;
    }
}
