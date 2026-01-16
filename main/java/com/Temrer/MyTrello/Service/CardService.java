package com.Temrer.MyTrello.Service;

import com.Temrer.MyTrello.Automation.AutomationEngine;
import com.Temrer.MyTrello.Automation.LuaEvents.CardAddedEvent;
import com.Temrer.MyTrello.Automation.LuaEvents.CardUpdatedEvent;
import com.Temrer.MyTrello.Automation.LuaEvents.EventContext;
import com.Temrer.MyTrello.Automation.LuaEvents.ItemDeletedEvent;
import com.Temrer.MyTrello.Repository.Repository;
import com.Temrer.MyTrello.models.Card;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class CardService {
    private final Repository repository;
    private final AutomationEngine engine;

    public CardService(Repository repository) {
        this.repository = repository;
        this.engine = null;
    }

    public CardService(Repository repository, AutomationEngine engine) {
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
        if (engine != null)
            engine.onEvent(new EventContext("CARD_MOVED"));
        repository.moveCard(cardId, targetListId, targetPosition);
    }

}
