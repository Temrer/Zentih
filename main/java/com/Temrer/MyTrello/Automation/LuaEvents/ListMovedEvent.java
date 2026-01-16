package com.Temrer.MyTrello.Automation.LuaEvents;

public class ListMovedEvent extends EventContext {
    public final int listId;
    public final int fromBoardId;
    public final int toBoardId;
    public final int position;
    public ListMovedEvent(Integer listId, Integer fromBoardId, Integer toBoardId, Integer position) {
        super("LIST_MOVED");
        this.listId = listId;
        this.fromBoardId = fromBoardId;
        this.toBoardId = toBoardId;
        this.position = position;
    }
}
