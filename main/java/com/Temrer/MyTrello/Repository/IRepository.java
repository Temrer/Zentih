package com.Temrer.MyTrello.Repository;

import com.Temrer.MyTrello.models.IBoard;
import com.Temrer.MyTrello.models.ICard;
import com.Temrer.MyTrello.models.IList;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface IRepository {
    public List<Map<String, String>> getBoards() throws SQLException;

    public List<Map<String, String>> fetchListsForBoard(int boardId) throws SQLException;

    public List<Map<String, String>> fetchLists() throws SQLException;

    public List<Map<String, String>> fetchCardsForList(int listId) throws SQLException;

    public List<Map<String, String>> fetchCards() throws SQLException;

    /// Setters
    public int addBoard(IBoard board) throws SQLException;

    public int addList(IList list, Integer boardId) throws SQLException;

    public int addCard(ICard card, Integer listId) throws SQLException;


    /// Updators
    public void updateBoard(IBoard board) throws SQLException;

    public void updateList(IList list) throws SQLException;

    public void updateCard(ICard card) throws SQLException;

    public void moveList(Integer listId, Integer targetBoardId, Integer targetPosition) throws SQLException;

    public void moveCard(Integer cardId, Integer targetListId, Integer targetPosition) throws SQLException;

    /// Destructors
    public void deleteBoard(int boardId) throws SQLException;

    public void deleteList(int listId) throws SQLException;

    public void deleteCard(int cardId) throws SQLException;
}
