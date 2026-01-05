package com.Temrer.MyTrello.Automation;

public class EventContext{
    public final String eventName;
    public final int cardId;
    public final int fromListId;
    public final int toListId;

    public EventContext(String eventName, int cardId, int fromListId, int toListId) {
        this.eventName = eventName;
        this.cardId = cardId;
        this.fromListId = fromListId;
        this.toListId = toListId;
    }

    @Override
    public String toString() {
        return eventName;
    }
}
