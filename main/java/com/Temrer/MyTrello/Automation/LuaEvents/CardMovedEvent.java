package com.Temrer.MyTrello.Automation.LuaEvents;

public class CardMovedEvent extends EventContext {
    public final int cardId;
    public final int fromListId;
    public final int toListId;
    public final int position;

    public CardMovedEvent(int cardId, int fromListId, int toListId, int position) {
        super("CARD_MOVED");
        this.cardId = cardId;
        this.fromListId = fromListId;
        this.toListId = toListId;
        this.position = position;
    }
}
