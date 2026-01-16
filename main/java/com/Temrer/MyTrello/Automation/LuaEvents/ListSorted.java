package com.Temrer.MyTrello.Automation.LuaEvents;

public class ListSorted extends EventContext {
    Integer listId;
    public ListSorted(Integer listId) {
        super("LIST_SORTED");
        this.listId = listId;
    }
}
