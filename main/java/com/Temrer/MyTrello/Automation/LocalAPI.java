package com.Temrer.MyTrello.Automation;

import com.Temrer.MyTrello.Service.BoardService;
import com.Temrer.MyTrello.Service.CardService;
import com.Temrer.MyTrello.Service.ListService;
import com.Temrer.MyTrello.data.DbUtils;

import java.sql.SQLException;

public class LocalAPI {
    private final CardService cardService;
    private final ListService listService;
    private final BoardService boardService;

    public LocalAPI(CardService cardService, ListService listService, BoardService boardService) {
        this.cardService = cardService;
        this.listService = listService;
        this.boardService = boardService;
    }

    public void moveCard(int cardId, int listId, int targetPosition) {
        try {
            cardService.moveCard(cardId, listId,targetPosition);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
