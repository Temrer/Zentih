package com.Temrer.MyTrello.Service;

import com.Temrer.MyTrello.Automation.AutomationEngine;
import com.Temrer.MyTrello.Automation.LuaEvents.ItemDeletedEvent;
import com.Temrer.MyTrello.Automation.LuaEvents.ListAddedEvent;
import com.Temrer.MyTrello.Automation.LuaEvents.ListMovedEvent;
import com.Temrer.MyTrello.Automation.LuaEvents.ListUpdatedEvent;
import com.Temrer.MyTrello.Repository.Repository;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class ListService {
    private final Repository repository;
    private final AutomationEngine engine;

    public ListService(Repository repository) {
        this.repository = repository;
        engine = null;
    }
    public ListService(Repository repository, AutomationEngine engine) {
        this.repository = repository;
        this.engine = engine;
    }

    public List<Map<String, String>> getAllLists() throws SQLException {
        return repository.fetchLists();
    }

    public List<Map<String, String>> getListsForBoard(int boardId) throws SQLException {
        return repository.fetchListsForBoard(boardId);
    }

    public void deleteList(int listId) throws SQLException {
        if (engine != null)
            engine.onEvent(new ItemDeletedEvent("LIST", listId));
        repository.deleteList(listId);
    }

    public void addList(int boardId, String name) throws SQLException {
        if (engine != null)
            engine.onEvent(new ListAddedEvent(name, boardId));
        repository.addList(new com.Temrer.MyTrello.models.List(name, 0), boardId);
    }

    public void updateList(int listId, String name) throws SQLException {
        if (engine != null)
            engine.onEvent(new ListUpdatedEvent(listId, name));
        repository.updateList(new com.Temrer.MyTrello.models.List(name, listId));
    }

    public void moveList(int listId, int targetBoardId, int targetPosition) throws SQLException {
        Integer oldBoard = Integer.parseInt(
                repository.fetchLists().stream()
                .filter(
                        e -> e.get("id")
                                .equals(String.valueOf(listId)
                        ))
                .toList()
                .getFirst()
                .get("board_id"));
        if (engine != null)
            engine.onEvent(new ListMovedEvent(listId, oldBoard, targetBoardId, targetPosition));
        repository.moveList(listId, targetBoardId, targetPosition);
    }

    public void addList(int boardId, String listName, List<Map<String, String>> cardsList) throws SQLException {
        if (engine != null)
            engine.onEvent(new ListAddedEvent(listName, boardId));


    }
}
