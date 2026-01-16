package com.Temrer.MyTrello.Automation.LuaEvents;

public class BoardUpdatedEvent extends EventContext {
    public final String newName;
    public Integer boardId;
    public BoardUpdatedEvent(Integer boardId, String newName) {
        super("BOARD_UPDATED");
        this.newName = newName;
        this.boardId = boardId;
    }
}
