package com.Temrer.MyTrello.Automation.LuaEvents;

public class ListAddedEvent extends EventContext {
    public final String listName;
    public final int boardId;
    public ListAddedEvent(String listName, int boardId) {
        super("LIST_ADDED");
        this.listName = listName;
        this.boardId = boardId;
    }
}
