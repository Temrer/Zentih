package com.Temrer.MyTrello.Repository;

import com.Temrer.MyTrello.View.Console.DbObjectTypes;
import com.Temrer.MyTrello.data.Database;
import com.Temrer.MyTrello.data.DbUtils;
import com.Temrer.MyTrello.models.IBoard;
import com.Temrer.MyTrello.models.ICard;
import com.Temrer.MyTrello.models.IList;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MemoryRepository implements IRepository {
    private List<Map<String, String>> boards;
    private List<Map<String, String>> lists;
    private List<Map<String, String>> cards;

    public MemoryRepository(List<Map<String, String>> boards,
                            List<Map<String, String>> lists,
                            List<Map<String, String>> cards) {
        this.boards = boards;
        this.lists = lists;
        this.cards = cards;
    }

    /// GETTERS
    public List<Map<String, String>> getBoards() throws SQLException {
        List<Map<String, String>> boardsCpy = new ArrayList<>();
        boards.forEach(board -> boardsCpy.add(Map.copyOf(board)));
        return boardsCpy;
    }

    public List<Map<String, String>> fetchListsForBoard(int boardId) throws SQLException {
        List<Map<String, String>> listsCpy = new ArrayList<>();
        lists.forEach(list -> {
            if (list.get("board_id").equals(String.valueOf(boardId))) listsCpy.add(Map.copyOf(list));
        });
        return listsCpy;
    }

    public List<Map<String, String>> fetchLists() throws SQLException {
        List<Map<String, String>> listsCpy = new ArrayList<>();
        lists.forEach(list -> listsCpy.add(Map.copyOf(list)));
        return listsCpy;
    }

    public List<Map<String, String>> fetchCardsForList(int listId) throws SQLException {
        List<Map<String, String>> cardsCpy = new ArrayList<>();
        cards.forEach(card -> {
            if (card.get("list_id").equals(String.valueOf(listId))) cardsCpy.add(Map.copyOf(card));
        });
        return cardsCpy;
    }

    public List<Map<String, String>> fetchCards() throws SQLException {
        List<Map<String, String>> cardsCpy = new ArrayList<>();
        cards.forEach(card -> cardsCpy.add(Map.copyOf(card)));
        return cardsCpy;
    }

    /// Setters
    public int addBoard(IBoard board) throws SQLException {
        int maxId = boards.stream().mapToInt(map -> Integer.parseInt(map.get("id"))).max().orElse(0);
        HashMap<String, String> newBoard = new HashMap<>();
        newBoard.put("id", String.valueOf(maxId + 1));
        newBoard.put("name", board.getName());
        boards.add(newBoard);
        return maxId + 1;
    }

    public int addList(IList list, Integer boardId) throws SQLException {
        int maxId = lists.stream().mapToInt(map -> Integer.parseInt(map.get("id"))).max().orElse(0);
        int maxPos = lists.stream()
                .filter(l -> l.get("board_id").equals(String.valueOf(boardId)))
                .mapToInt(l -> Integer.parseInt(l.get("position")))
                .max()
                .orElse(0);

        HashMap<String, String> newList = new HashMap<>();
        newList.put("id", String.valueOf(maxId + 1));
        newList.put("name", list.getName());
        newList.put("board_id", String.valueOf(boardId));
        newList.put("position", String.valueOf(maxPos + 1));
        lists.add(newList);
        return maxId + 1;
    }

    public int addCard(ICard card, Integer listId) throws SQLException {
        int maxId = cards.stream().mapToInt(map -> Integer.parseInt(map.get("id"))).max().orElse(0);
        int maxPos = cards.stream()
                .filter(c -> c.get("list_id").equals(String.valueOf(listId)))
                .mapToInt(c -> Integer.parseInt(c.get("position")))
                .max()
                .orElse(0);

        HashMap<String, String> newCard = new HashMap<>();
        newCard.put("id", String.valueOf(maxId + 1));
        newCard.put("name", card.getName());
        newCard.put("description", card.getDescription());
        newCard.put("list_id", String.valueOf(listId));
        newCard.put("position", String.valueOf(maxPos + 1));
        cards.add(newCard);
        return maxId + 1;
    }


    /// Updators
    public void updateBoard(IBoard board) throws SQLException {
        boards.stream()
                .filter(b -> b.get("id").equals(String.valueOf(board.getID())))
                .findFirst()
                .ifPresent(b -> ((HashMap<String, String>) b).put("name", board.getName()));
    }

    public void updateList(IList list) throws SQLException {
        lists.stream()
                .filter(l -> l.get("id").equals(String.valueOf(list.getID())))
                .findFirst()
                .ifPresent(l -> ((HashMap<String, String>) l).put("name", list.getName()));
    }

    public void updateCard(ICard card) throws SQLException {
        cards.stream()
                .filter(c -> c.get("id").equals(String.valueOf(card.getID())))
                .findFirst()
                .ifPresent(c -> {
                    HashMap<String, String> mutableCard = (HashMap<String, String>) c;
                    mutableCard.put("name", card.getName());
                    mutableCard.put("description", card.getDescription());
                });
    }

    public void moveList(Integer listId, Integer targetBoardId, Integer targetPosition) throws SQLException {
        lists.stream()
                .filter(l -> l.get("id").equals(String.valueOf(listId)))
                .findFirst()
                .ifPresent(l -> {
                    HashMap<String, String> mutableList = (HashMap<String, String>) l;
                    String oldBoardId = mutableList.get("board_id");
                    int oldPosition = Integer.parseInt(mutableList.get("position"));

                    // Update the list being moved
                    mutableList.put("board_id", String.valueOf(targetBoardId));
                    mutableList.put("position", String.valueOf(targetPosition));

                    // Adjust positions in old board if needed
                    if (!oldBoardId.equals(String.valueOf(targetBoardId))) {
                        lists.stream()
                                .filter(other -> other.get("board_id").equals(oldBoardId))
                                .filter(other -> Integer.parseInt(other.get("position")) > oldPosition)
                                .forEach(other -> {
                                    HashMap<String, String> mutableOther = (HashMap<String, String>) other;
                                    int pos = Integer.parseInt(mutableOther.get("position"));
                                    mutableOther.put("position", String.valueOf(pos - 1));
                                });
                    }

                    // Shift items in target board
                    lists.stream()
                            .filter(other -> other.get("board_id").equals(String.valueOf(targetBoardId)))
                            .filter(other -> !other.get("id").equals(String.valueOf(listId)))
                            .filter(other -> Integer.parseInt(other.get("position")) >= targetPosition)
                            .forEach(other -> {
                                HashMap<String, String> mutableOther = (HashMap<String, String>) other;
                                int pos = Integer.parseInt(mutableOther.get("position"));
                                mutableOther.put("position", String.valueOf(pos + 1));
                            });
                });
    }

    public void moveCard(Integer cardId, Integer targetListId, Integer targetPosition) throws SQLException {
        cards.stream()
                .filter(c -> c.get("id").equals(String.valueOf(cardId)))
                .findFirst()
                .ifPresent(c -> {
                    HashMap<String, String> mutableCard = (HashMap<String, String>) c;
                    String oldListId = mutableCard.get("list_id");
                    int oldPosition = Integer.parseInt(mutableCard.get("position"));

                    // Update the card being moved
                    mutableCard.put("list_id", String.valueOf(targetListId));
                    mutableCard.put("position", String.valueOf(targetPosition));

                    // Adjust positions in old list if needed
                    if (!oldListId.equals(String.valueOf(targetListId))) {
                        cards.stream()
                                .filter(other -> other.get("list_id").equals(oldListId))
                                .filter(other -> Integer.parseInt(other.get("position")) > oldPosition)
                                .forEach(other -> {
                                    HashMap<String, String> mutableOther = (HashMap<String, String>) other;
                                    int pos = Integer.parseInt(mutableOther.get("position"));
                                    mutableOther.put("position", String.valueOf(pos - 1));
                                });
                    }

                    // Shift items in target list
                    cards.stream()
                            .filter(other -> other.get("list_id").equals(String.valueOf(targetListId)))
                            .filter(other -> !other.get("id").equals(String.valueOf(cardId)))
                            .filter(other -> Integer.parseInt(other.get("position")) >= targetPosition)
                            .forEach(other -> {
                                HashMap<String, String> mutableOther = (HashMap<String, String>) other;
                                int pos = Integer.parseInt(mutableOther.get("position"));
                                mutableOther.put("position", String.valueOf(pos + 1));
                            });
                });
    }

    /// Destructors
    public void deleteBoard(int boardId) throws SQLException {
        boards.removeIf(b -> b.get("id").equals(String.valueOf(boardId)));
        // Cascade delete lists
        List<Map<String, String>> listsToDelete = new ArrayList<>(
                lists.stream().filter(l -> l.get("board_id").equals(String.valueOf(boardId))).toList()
        );
        listsToDelete.forEach(l -> {
            try {
                deleteList(Integer.parseInt(l.get("id")));
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public void deleteList(int listId) throws SQLException {
        lists.removeIf(l -> l.get("id").equals(String.valueOf(listId)));
        // Cascade delete cards
        cards.removeIf(c -> c.get("list_id").equals(String.valueOf(listId)));
    }

    public void deleteCard(int cardId) throws SQLException {
        cards.removeIf(c -> c.get("id").equals(String.valueOf(cardId)));
    }
}
