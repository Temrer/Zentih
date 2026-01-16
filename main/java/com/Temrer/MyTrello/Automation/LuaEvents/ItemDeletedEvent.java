package com.Temrer.MyTrello.Automation.LuaEvents;

public class ItemDeletedEvent extends EventContext {
    public final String Type;
    public final Integer id;
    public ItemDeletedEvent(String Type, Integer id) {
        super("ITEM_DELETED");
        this.Type = Type;
        this.id = id;
    }
}
