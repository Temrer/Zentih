package com.Temrer.MyTrello.Service;

import com.Temrer.MyTrello.Automation.AutomationEngine;
import com.Temrer.MyTrello.Automation.LocalAPI;
import com.Temrer.MyTrello.Repository.Repository;
import com.Temrer.MyTrello.models.Board;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class BoardService {
    private final Repository repository;
    private final AutomationEngine engine;

    public BoardService(Repository repository) {
        this.repository = repository;
        this.engine = null;
    }

    public BoardService(Repository repository, AutomationEngine engine) {
        this.repository = repository;
        this.engine = engine;
    }

    public List<Map<String, String>> getAllBoards() throws SQLException {
        return repository.getBoards();
    }

    public void deleteBoard(int boardId) throws SQLException {
        repository.deleteBoard(boardId);
    }

    public void addBoard(String name) throws SQLException {
        repository.addBoard(new Board(name, 0));
    }

    public void updateBoard(int boardId, String name) throws SQLException {
        repository.updateBoard(new Board(name, boardId));
    }
}
