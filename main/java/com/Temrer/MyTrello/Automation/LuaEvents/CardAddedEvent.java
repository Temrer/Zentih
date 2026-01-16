package com.Temrer.MyTrello.Automation.LuaEvents;

public class CardAddedEvent extends EventContext {
    String cardName;
    String cardDesc;
    Integer listId;

    public CardAddedEvent(String cardName, Integer listId, String cardDesc) {
        super("CARD_ADDED");
        this.cardName = cardName;
        this.listId = listId;
        this.cardDesc = cardDesc;
    }
}
