package com.Temrer.MyTrello.View.GUI.Events;

import javafx.event.Event;
import javafx.event.EventType;


/**
 * Card hover event.
 * Event is fired when card is hovered over another card.
 */
public class CardDroppedEvent extends Event {
    public static final EventType<CardDroppedEvent> CARD_HOVER =
            new EventType<>(Event.ANY, "CARD_HOVER");

    private final int cardId;
    private final int listId;

    /**
     * @param cardId ID of the card that is hovered over.
     * @param listId ID of the list where the card is dropped.
     */
    public CardDroppedEvent(int cardId, int listId){
        super(CARD_HOVER);
        this.cardId = cardId;
        this.listId = listId;
    }

    /**
     * @return The ID of the card that is hovered over.
     */
    public int getCardId() {return cardId;}

    /**
     * @return The ID of the list where the card is dropped.
     */
    public int getListId() {return listId;}

}
