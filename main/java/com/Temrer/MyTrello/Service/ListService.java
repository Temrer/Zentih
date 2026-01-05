package com.Temrer.MyTrello.Service;

import com.Temrer.MyTrello.Repository.Repository;

import javax.swing.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class ListService {
    private final Repository repository;

    public ListService(Repository repository) {
        this.repository = repository;
    }

    public List<Map<String, String>> getAllLists() throws SQLException {
        return repository.fetchLists();
    }

    public List<Map<String, String>> getListsForBoard(int boardId) throws SQLException {
        return repository.fetchListsForBoard(boardId);
    }

    public void deleteList(int listId) throws SQLException {
        repository.deleteList(listId);
    }

    public void addList(int boardId, String name) throws SQLException {
        repository.addList(new com.Temrer.MyTrello.models.List(name, 0), boardId);
    }

    public void updateList(int listId, String name) throws SQLException {
        repository.updateList(new com.Temrer.MyTrello.models.List(name, listId));
    }

    public void moveList(int listId, int targetBoardId, int targetPosition) throws SQLException {
        repository.moveList(listId, targetBoardId, targetPosition);
    }

}
