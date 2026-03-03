package com.Temrer.MyTrello.Service;

import com.Temrer.MyTrello.Automation.AutomationEngine;
import com.Temrer.MyTrello.Automation.LuaEvents.*;
import com.Temrer.MyTrello.Repository.IRepository;
import com.Temrer.MyTrello.models.Card;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class CardService {
    private final IRepository repository;
    private final AutomationEngine engine;

    public CardService(IRepository repository) {
        this.repository = repository;
        this.engine = null;
    }

    public CardService(IRepository repository, AutomationEngine engine) {
        this.repository = repository;
        this.engine = engine;
    }

    public List<Map<String, String>> getAllCards() throws SQLException {
        return repository.fetchCards();
    }

    public List<Map<String, String>> getCardsForList(int listId) throws SQLException {
        return repository.fetchCardsForList(listId);
    }

    public int countCardsInList(int listId) throws SQLException {
        return repository.fetchCardsForList(listId).size();
    }

    public void deleteCard(int cardId) throws SQLException {
        if (engine != null)
            engine.onEvent(new ItemDeletedEvent("CARD", cardId));
        repository.deleteCard(cardId);
    }

    public int addCard(int listId, String name, String description) throws SQLException {

        if (engine != null)
            engine.onEvent(new CardAddedEvent(name, listId, description));
        return repository.addCard(new Card(name, description, 0), listId);
    }

    public void updateCard(int cardId, String name, String description) throws SQLException {
        if (engine != null)
            engine.onEvent(new CardUpdatedEvent(cardId, name, description));
        repository.updateCard(new Card(name, description, cardId));
    }

    public void moveCard(int cardId, int targetListId, int targetPosition) throws SQLException {
        int oldPosition = getPositionOfCard(cardId);
        System.err.println(String.format("Moving card %d from pos %d to pos %d", cardId, oldPosition, targetPosition));

        if (oldPosition == targetPosition && targetListId == getListIdOfCard(cardId)) return;
        System.err.println(repository.fetchCardsForList(targetListId));
        System.err.println("Caling automation engine");
        if (engine != null)
            engine.onEvent(new CardMovedEvent(cardId, targetListId, targetPosition));

        System.err.println(repository.fetchCardsForList(targetListId));
        System.err.println("Moving card");
        repository.moveCard(cardId, targetListId, targetPosition);
        System.err.println(repository.fetchCardsForList(targetListId));
    }

    public Card getCard(int cardId) throws SQLException {
        int id;
        int listId;
        String name;
        String description;

        Map<String,String> card = repository.fetchCards().stream().filter(e -> e.get("id").equals(String.valueOf(cardId))).toList().getFirst();
        if (card == null) return null;
        id = Integer.parseInt(card.get("id"));
        name = card.get("title");
        description = card.get("description");

        return new Card(name, description, id);
    }

    public int getListIdOfCard(int cardId) throws SQLException {
        return Integer.parseInt(repository.fetchCards().stream().filter(e -> e.get("id").equals(String.valueOf(cardId))).toList().getFirst().get("list_id"));
    }

    public int getPositionOfCard(int cardId) throws SQLException {
        return Integer.parseInt(repository.fetchCards().stream().filter(e -> e.get("id").equals(String.valueOf(cardId))).toList().getFirst().get("position"));
    }

}
