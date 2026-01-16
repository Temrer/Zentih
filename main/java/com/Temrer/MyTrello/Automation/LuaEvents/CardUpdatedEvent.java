package com.Temrer.MyTrello.Automation.LuaEvents;

public class CardUpdatedEvent extends EventContext {
    Integer cardId;
    String newName;
    String newDesc;
    public CardUpdatedEvent(Integer cardId, String newName, String newDesc) {
        super("CARD_UPDATED");
        this.cardId = cardId;
        this.newName = newName;
        this.newDesc = newDesc;
    }
}
