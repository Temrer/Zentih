package com.Temrer.MyTrello.Automation;

import com.Temrer.MyTrello.Service.*;
import com.Temrer.MyTrello.models.Card;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LocalAPI {
    private final CardService cardService;
    private final ListService listService;
    private final BoardService boardService;
    private final IUiService uiService;

    public LocalAPI(CardService cardService, ListService listService, BoardService boardService, IUiService uiService) {
        this.cardService = cardService;
        this.listService = listService;
        this.boardService = boardService;
        this.uiService = uiService;
    }

    private LuaValue convertObjectToLuaValue(Object object) {
        if(object instanceof Map) return convertMapToLuaTable((Map<?, ?>) object);
        if(object instanceof List) return convertListToLuaTable((List<?>) object);
        if(object instanceof Card) return convertMapToLuaTable(Map.of(
                "title", ((Card) object).getName(),
                "description", ((Card) object).getDescription(),
                "id", String.valueOf(((Card) object).getID())));
        return CoerceJavaToLua.coerce(object);
    }

    private LuaTable convertMapToLuaTable(Map<?,?> map) {
        LuaTable luaTable = new LuaTable();
        for(Map.Entry<?,?> entry : map.entrySet()){
            LuaValue convertedKey   = convertObjectToLuaValue(entry.getKey());
            LuaValue convertedValue = convertObjectToLuaValue(entry.getValue());
            luaTable.set(convertedKey, convertedValue);
        }
        return luaTable;
    }

    private LuaTable convertListToLuaTable(List<?> list) {
        LuaTable luaTable = new LuaTable();
        int luaIndex = 1;
        for(Object item : list){
            luaTable.set(luaIndex, convertObjectToLuaValue(item));
            luaIndex++;
        }
        return luaTable;
    }

    public LuaTable getListsForBoard(int BoardID){
        try {
            return convertListToLuaTable(List.copyOf(listService.getListsForBoard(BoardID)));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void refresh(int listId){
        uiService.refresh(listId);
    }

    public LuaTable getCardsForList(int listId){
        try {
            return convertListToLuaTable(List.copyOf(cardService.getCardsForList(listId)));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public LuaValue getCard(int cardId){
        try {
            return convertObjectToLuaValue(cardService.getCard(cardId));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void moveCard(int cardId, int listId, int targetPosition) {
        try {
            cardService.moveCard(cardId, listId,targetPosition);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void createCard(String name, String description, int listId) {
        try {
            cardService.addCard(listId, name, description);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void moveList(int listId, int boardId, int targetPosition) {
        try {
            listService.moveList(listId, boardId, targetPosition);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void createList(String name, int boardId) {
        try {
            listService.addList(boardId, name);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void removeItem(String type, int id) {
        try {
            if (type.equals("LIST")) {
                listService.deleteList(id);
            } else if (type.equals("CARD")) {
                cardService.deleteCard(id);
            } else if (type.equals("BOARD")) {
                boardService.deleteBoard(id);
            } else {
                throw new IllegalArgumentException("Unknown item type: '" + type + "'. Expected: LIST, CARD, or BOARD.");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateList(int id, String name) {
        try{
            listService.updateList(id, name);
        }catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    public void updateCard(int id, String name, String description) {
        try{
            cardService.updateCard(id, name, description);
        }catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    public void generateList(String name, int boardId, List<List<String>> cards) {
        Integer listId;
        try{
            listService.addList(boardId, name);
            listId = Integer.parseInt(listService.getListsForBoard(boardId).stream()
                    .filter(e -> e.get("name").equals(name))
                    .toList()
                    .getLast()
                    .get("id"));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        for (List<String> card : cards) {
            try {
                cardService.addCard(listId, card.get(0), card.get(1));
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void sortList(int listId, List<Integer> positions) {
        List<Map<String, String>> cards;
        try {
            cards = cardService.getCardsForList(listId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (cards.size() != positions.size()) {
            throw new IllegalArgumentException("Card count (" + cards.size() +
                    ") does not match positions provided (" + positions.size() + ")");
        }


        List<Integer> newCards = new ArrayList<>();
        Map<Integer, Integer> invPos = new HashMap<>();
        for(int i = 0; i < positions.size(); i++){
            invPos.put(positions.get(i), i);
        }
        for(int i=0; i<cards.size(); i++){
            newCards.add(invPos.get(i));
        }

        try {
            listService.sortList(listId, newCards);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void cloneList(int listId, String newName) {
        Map<String, String> list;
        List<Map<String, String>> cards;
        try {
            list = listService.getAllLists().stream()
                    .filter(e -> e.get("id").equals(String.valueOf(listId)))
                    .toList()
                    .getFirst();

            cards = cardService.getCardsForList(listId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        if (newName.isBlank())
            newName = list.get("name") + " (copy)";
        try{
            listService.addList(Integer.parseInt(list.get("board_id")), newName, cards);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}
