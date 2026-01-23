package com.Temrer.MyTrello.Service;

import com.Temrer.MyTrello.Automation.AutomationEngine;
import com.Temrer.MyTrello.Automation.LuaEvents.BoardAddedEvent;
import com.Temrer.MyTrello.Automation.LuaEvents.BoardUpdatedEvent;
import com.Temrer.MyTrello.Automation.LuaEvents.ItemDeletedEvent;
import com.Temrer.MyTrello.Repository.IRepository;
import com.Temrer.MyTrello.models.Board;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class BoardService {
    private final IRepository repository;
    private final AutomationEngine engine;

    public BoardService(IRepository repository) {
        this.repository = repository;
        this.engine = null;
    }

    public BoardService(IRepository repository, AutomationEngine engine) {
        this.repository = repository;
        this.engine = engine;
    }

    public List<Map<String, String>> getAllBoards() throws SQLException {
        return repository.getBoards();
    }

    public void deleteBoard(int boardId) throws SQLException {
        if (engine != null)
            engine.onEvent(new ItemDeletedEvent("BOARD", boardId));
        repository.deleteBoard(boardId);
    }

    public void addBoard(String name) throws SQLException {
        if (engine != null)
            engine.onEvent(new BoardAddedEvent(name));
        int id = repository.addBoard(new Board(name, 0));
        System.out.println(id);
    }

    public void updateBoard(int boardId, String name) throws SQLException {
        if (engine != null)
            engine.onEvent(new BoardUpdatedEvent(boardId, name));
        repository.updateBoard(new Board(name, boardId));
    }
}
