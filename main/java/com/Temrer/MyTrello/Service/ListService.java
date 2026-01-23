package com.Temrer.MyTrello.Service;

import com.Temrer.MyTrello.Automation.AutomationEngine;
import com.Temrer.MyTrello.Automation.LuaEvents.*;
import com.Temrer.MyTrello.Repository.IRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class ListService {
    private final IRepository repository;
    private final AutomationEngine engine;

    public ListService(IRepository repository) {
        this.repository = repository;
        engine = null;
    }
    public ListService(IRepository repository, AutomationEngine engine) {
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

    public int addList(int boardId, String name) throws SQLException {
        if (engine != null)
            engine.onEvent(new ListAddedEvent(name, boardId));
        return repository.addList(new com.Temrer.MyTrello.models.List(name, 0), boardId);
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
        int id = repository.addList(new com.Temrer.MyTrello.models.List(listName, 0), boardId);

        for (Map<String, String> card : cardsList) {
            if (engine != null)
                engine.onEvent(new ItemDeletedEvent("CARD", Integer.parseInt(card.get("id"))));
            repository.addCard(new com.Temrer.MyTrello.models.Card(card.get("name"), card.get("description"), 0), id);
        }
    }

    public void sortList(int listId, List<Integer> cardIds) throws SQLException {
        for (int i = 0; i < cardIds.size(); i++) {
            int cardId = Integer.parseInt(repository.fetchCardsForList(listId).get(cardIds.get(i)).get("id"));
            if (engine != null)
                engine.onEvent(new CardMovedEvent(cardId, listId, listId, i));
            repository.moveCard(cardId, listId, i);
        }
    }
}
