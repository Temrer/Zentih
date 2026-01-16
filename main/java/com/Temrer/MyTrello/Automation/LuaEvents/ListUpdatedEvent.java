package com.Temrer.MyTrello.Automation.LuaEvents;

public class ListUpdatedEvent extends EventContext {
    public final String newName;
    public Integer listId;
    public ListUpdatedEvent(Integer listId, String newName) {
        super("LIST_UPDATED");
        this.newName = newName;
        this.listId = listId;
    }
}
