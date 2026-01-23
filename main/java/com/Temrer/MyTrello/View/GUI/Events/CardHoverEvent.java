package com.Temrer.MyTrello.View.GUI.Events;

import javafx.event.Event;
import javafx.event.EventType;


/**
 * Card hover event.
 * Event is fired when card is hovered over another card.
 */
public class CardHoverEvent extends Event {
    public static final EventType<CardHoverEvent> CARD_HOVER =
            new EventType<>(Event.ANY, "CARD_HOVER");

    private final int cardId;
    private final int position;

    /**
     * @param cardId ID of the card that is hovered over.
     * @param above true if card is above the middle hovered card, false otherwise.
     */
    public CardHoverEvent(int cardId, boolean above) {
        super(CARD_HOVER);
        this.cardId = cardId;
        this.position = above ? -1 : 0;
    }

    /**
     * @return The ID of the card that is hovered over.
     */
    public int getCardId() {return cardId;}

    /**
     * @return A modifier value indicating the position where the card is hovered over.
     * Position = position(CardHoveredOver) + modifier
     */
    public int getPosition() {return position;}

}
