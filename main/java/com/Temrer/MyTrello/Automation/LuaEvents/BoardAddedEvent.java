package com.Temrer.MyTrello.Automation.LuaEvents;

public class BoardAddedEvent extends EventContext {
    public final String boardName;
    public BoardAddedEvent(String boardName) {
        super("BOARD_ADDED");
        this.boardName = boardName;
    }
}
