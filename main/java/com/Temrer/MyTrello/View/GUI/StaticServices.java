package com.Temrer.MyTrello.View.GUI;

import com.Temrer.MyTrello.Repository.MemoryRepository;
import com.Temrer.MyTrello.Service.BoardService;
import com.Temrer.MyTrello.Service.CardService;
import com.Temrer.MyTrello.Service.IUiService;
import com.Temrer.MyTrello.Service.ListService;

import java.sql.SQLException;

public class StaticServices {
    public static BoardService boardService;
    public static CardService cardService;
    public static ListService listService;
    public static IUiService uiService;

    public static BoardService memBoardService;
    public static CardService memCardService;
    public static ListService memListService;

    private static MemoryRepository memRepo;

    public static void init(BoardService boardService, CardService cardService, ListService listService, IUiService uiService) {
        StaticServices.boardService = boardService;
        StaticServices.cardService = cardService;
        StaticServices.listService = listService;
        StaticServices.uiService = uiService;
        try {
            StaticServices.memRepo = new MemoryRepository(boardService.getAllBoards(),
                    listService.getAllLists(), cardService.getAllCards());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        StaticServices.memBoardService = new BoardService(memRepo);
        StaticServices.memCardService = new CardService(memRepo);
        StaticServices.memListService = new ListService(memRepo);
    }

    public static int gui2db(int position) {return position+1;}
    public static int db2gui(int position) {return position-1;}

}
