package com.Temrer.MyTrello.Repository;

import com.Temrer.MyTrello.View.Console.DbObjectTypes;
import com.Temrer.MyTrello.data.Database;
import com.Temrer.MyTrello.data.DbUtils;
import com.Temrer.MyTrello.models.IBoard;
import com.Temrer.MyTrello.models.ICard;
import com.Temrer.MyTrello.models.IList;

import java.sql.SQLException;
import java.util.*;

public class Repository implements IRepository {
    /// GETTERS
    public List<Map<String, String>> getBoards() throws SQLException {
        return DbUtils.fetchBoards(Database.getConnection());
    }

    public List<Map<String, String>> fetchListsForBoard(int boardId) throws SQLException {
        return DbUtils.fetchListsForBoard(boardId, Database.getConnection());
    }

    public List<Map<String, String>> fetchLists() throws SQLException {
        return DbUtils.fetchLists(Database.getConnection());
    }

    public List<Map<String, String>> fetchCardsForList(int listId) throws SQLException {
        return DbUtils.fetchCardsForList(listId, Database.getConnection());
    }

    public List<Map<String, String>> fetchCards() throws SQLException {
        return DbUtils.fetchCards(Database.getConnection());
    }

    /// Setters
    public int addBoard(IBoard board) throws SQLException {
        return Database.initBoard(board.getName());
    }

    public int addList(IList list, Integer boardId) throws SQLException {
        return Database.initList(boardId, list.getName());
    }

    public int addCard(ICard card, Integer listId) throws SQLException {
        return Database.initCard(listId, card.getName(), card.getDescription());
    }


    /// Updators
    public void updateBoard(IBoard board) throws SQLException {
        Database.updateBoard(board.getID(), board.getName());
    }
    public void updateList(IList list) throws SQLException {
        Database.updateList(list.getID(), list.getName());
    }
    public void updateCard(ICard card) throws SQLException {
        Database.updateCard(card.getID(), card.getName(), card.getDescription());
    }
    public void moveList(Integer listId, Integer targetBoardId, Integer targetPosition) throws SQLException {
        Database.moveItem(DbObjectTypes.LIST, listId, targetBoardId, targetPosition);
    }
    public void moveCard(Integer cardId, Integer targetListId, Integer targetPosition) throws SQLException {
        Database.moveItem(DbObjectTypes.CARD, cardId, targetListId, targetPosition);
    }

    /// Destructors
    //TODO: fix positions when deleting
    public void deleteBoard(int boardId) throws SQLException {
        Database.deleteItem(DbObjectTypes.BOARD, boardId);
    }
    public void deleteList(int listId) throws SQLException {
        Database.deleteItem(DbObjectTypes.LIST, listId);
    }
    public void deleteCard(int cardId) throws SQLException {
        Database.deleteItem(DbObjectTypes.CARD, cardId);
    }

}
