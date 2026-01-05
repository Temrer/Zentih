package com.Temrer.MyTrello.View.Console.Lantern;

import com.Temrer.MyTrello.Automation.AutomationEngine;
import com.Temrer.MyTrello.Repository.Repository;
import com.Temrer.MyTrello.Service.BoardService;
import com.Temrer.MyTrello.Service.CardService;
import com.Temrer.MyTrello.Service.ListService;

import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.Terminal;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

public class TMenu implements Runnable {
    Terminal terminal;
    Screen screen;
    WindowBasedTextGUI textGUI;
    BasicWindow mainWindow;

    BoardService boardService;
    ListService listService;
    CardService cardService;
    
    public TMenu(Terminal terminal, Repository repository, AutomationEngine engine) {
        this.terminal = terminal;
        boardService = new BoardService(repository);
        listService = new ListService(repository);
        cardService = new CardService(repository, engine);
    }

    public void Tui() throws IOException {
        screen = new TerminalScreen(terminal);
        screen.startScreen();
        textGUI = new MultiWindowTextGUI(screen);
        mainWindow = new BasicWindow("Lanterna");
        mainWindow.setHints(List.of(Window.Hint.FULL_SCREEN));
        
        showMainMenu();
        
        textGUI.addWindowAndWait(mainWindow);
    }

    private void showMainMenu() {
        Panel menu = new Panel(new LinearLayout(Direction.VERTICAL));
        menu.addComponent(new Label("Menu") );
        menu.addComponent(new Button("Create", () -> safeRun(this::showCreatePage)));
        menu.addComponent(new Button("Modify", () -> safeRun(this::showModifyPage)));
        menu.addComponent(new Button("Move", () -> safeRun(this::showMovePage)));
        menu.addComponent(new Button("Delete", () -> safeRun(this::showDeletePage)));
        
        mainWindow.setComponent(menu);
    }
    private void showCreatePage() {
        Panel menu = new Panel(new LinearLayout(Direction.VERTICAL));
        menu.addComponent(new Label("Create Page"));
        menu.addComponent(new Button("Create Board", () -> safeRun(this::showCreateBoard)));
        menu.addComponent(new Button("Create List", () -> safeRun(this::showCreateList)));
        menu.addComponent(new Button("Create Card", () -> safeRun(this::showCreateCard)));
        menu.addComponent(new Button("Back", this::showMainMenu));
        
        mainWindow.setComponent(menu);
    }

    public void showCreateBoard() throws IOException {
        FormBuilder fb = new FormBuilder(
                List.of(new FormField("", "Name")),
                (data) -> {
                    try {
                        boardService.addBoard((String) data.get("Name"));
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                this::showCreatePage
        );
        
        mainWindow.setComponent(fb.getPanel());
    }

    public void showCreateList() throws IOException {
        List<Map<String, String>> boards;
        try {
            boards = boardService.getAllBoards();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        
        FormBuilder fb = new FormBuilder(
                List.of(
                        new FormField(boards.stream().map(e -> e.get("name")).toList(), "Board"),
                        new FormField("", "Name")
                ),
                (data) -> {
                    try {
                        listService.addList(
                                Integer.parseInt(boards.get((int) data.get("Board")).get("id")),
                                (String) data.get("Name"));
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                this::showCreatePage
        );

        mainWindow.setComponent(fb.getPanel());
    }

    public void showCreateCard() throws IOException {
        List<Map<String, String>> lists;
        try {
            lists = listService.getAllLists();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        
        FormBuilder fb = new FormBuilder(
                List.of(
                        new FormField(lists.stream().map(e -> e.get("name")).toList(), "List"),
                        new FormField("", "Name"),
                        new FormField("", "Description")
                ),
                (data) -> {
                    try {
                        cardService.addCard(
                                Integer.parseInt(lists.get((int) data.get("List")).get("id")),
                                (String) data.get("Name"),
                                (String) data.get("Description"));
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                this::showCreatePage
        );

        mainWindow.setComponent(fb.getPanel());
    }

    private void showModifyPage() {
        Panel menu = new Panel(new LinearLayout(Direction.VERTICAL));
        menu.addComponent(new Label("Modify Page"));
        menu.addComponent(new Button("Modify Board", () -> safeRun(this::showModifyBoard)));
        menu.addComponent(new Button("Modify List", () -> safeRun(this::showModifyList)));
        menu.addComponent(new Button("Modify Card", () -> safeRun(this::showModifyCard)));
        menu.addComponent(new Button("Back", this::showMainMenu));
        
        mainWindow.setComponent(menu);
    }

    public void showModifyBoard() throws IOException {
        List<Map<String, String>> boards;
        try {
            boards = boardService.getAllBoards();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        
        FormBuilder fb = new FormBuilder(
                List.of(
                        new FormField(boards.stream().map(e -> e.get("name")).toList(), "Board"),
                        new FormField("", "Name")
                ),
                (data) -> {
                    Map<String, Object> newData = CheckInput(boards, data, "Board");
                    try {
                        boardService.updateBoard(
                                Integer.parseInt((String) newData.get("id")),
                                (String) newData.get("name")
                        );
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                this::showModifyPage
        );
        
        mainWindow.setComponent(fb.getPanel());
    }

    public void showModifyList() throws IOException {
        List<Map<String, String>> lists;
        try {
            lists = listService.getAllLists();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        
        FormBuilder fb = new FormBuilder(
                List.of(
                        new FormField(lists.stream().map(e -> e.get("name")).toList(), "List"),
                        new FormField("", "Title")
                ),
                (data) -> {
                    Map<String, Object> newData = CheckInput(lists, data, "List");
                    try {
                        listService.updateList(
                                Integer.parseInt((String) newData.get("id")),
                                (String) newData.get("name")
                        );
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                this::showModifyPage
        );
        
        mainWindow.setComponent(fb.getPanel());
    }

    public void showSelectItem(List<Map<String, String>> items, String label, IThrowingConsumer<Integer> callback) throws IOException {
        BasicWindow window = new BasicWindow("Select Item");
        AtomicReference<Integer> selected_id = new AtomicReference<>(-1);
        
        FormBuilder fb = new FormBuilder(
                List.of(new FormField(items.stream().map(e -> e.get("name")).toList(), label)),
                (data) -> {
                    selected_id.set(Integer.parseInt(items.get((int) data.get(label)).get("id")));
                    window.close();
                },
                window::close
        );
        
        window.setComponent(fb.getPanel());
        textGUI.addWindowAndWait(window);

        System.out.println(selected_id.get());
        if (selected_id.get() != -1) {
            callback.accept(selected_id.get());
        }
    }

    public void showModifyCard() throws IOException {
        List<Map<String, String>> cards;
        List<Map<String, String>> lists;
        AtomicReference<Integer> list_id = new AtomicReference<>(-1);

        try {
            lists = listService.getAllLists();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        showSelectItem(lists, "List", list_id::set);
        if (list_id.get() == -1) {
            return;
        }
        try {
            cards = cardService.getCardsForList(list_id.get());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        System.out.println(cards);
        
        if (cards.isEmpty()) {
            showWarning(mainWindow, "No cards in this list", this::showModifyPage);
            return;
        }
        
        FormBuilder fb = new FormBuilder(
                List.of(
                        new FormField(cards.stream().map(e -> e.get("title")).toList(), "Card"),
                        new FormField("", "Title"),
                        new FormField("", "Description")
                ),
                (data) -> {
                    Map<String, Object> newData = CheckInput(cards, data, "Card");
                    try {
                        cardService.updateCard(
                                Integer.parseInt((String) newData.get("id")),
                                (String) newData.get("title"),
                                (String) newData.get("description")
                        );
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                this::showModifyPage
        );

        System.out.println("Created Form");
        mainWindow.setComponent(fb.getPanel());
    }

    private void showWarning(BasicWindow window, String message, Runnable callback) {
        Panel menu = new Panel(new LinearLayout(Direction.VERTICAL));
        menu.addComponent(new Label(message));
        menu.addComponent(new Button("Confirm", callback));
        window.setComponent(menu);
    }

    private void showMovePage() {
        // Placeholder for move functionality
        Panel menu = new Panel(new LinearLayout(Direction.VERTICAL));
        menu.addComponent(new Button("Move List", () -> safeRun(this::showMoveList)));
        menu.addComponent(new Button("Move Card", () -> safeRun(this::showMoveCard)));
        menu.addComponent(new Button("Back", this::showMainMenu));
        mainWindow.setComponent(menu);
    }

    private void showMoveList() throws IOException {
        AtomicReference<Integer> list_id = new AtomicReference<>(-1);
        AtomicReference<Integer> board_id = new AtomicReference<>(-1);

        List<Map<String, String>> boards;
        List<Map<String, String>> lists;

        try{
            lists  = listService.getAllLists();
            boards = boardService.getAllBoards();
        }catch (SQLException e){
            throw new RuntimeException(e);
        }

        showSelectItem(lists, "List", list_id::set);
        Map<String ,String> list = lists.stream().filter(e -> String.valueOf(list_id.get()).equals(e.get("id"))).findFirst().orElseThrow();


        Panel menu = new Panel(new LinearLayout(Direction.VERTICAL));
        AtomicBoolean cancelled = new AtomicBoolean(true);

        System.out.println(lists);
        showSelectItem(boards, "Board", (id) -> {
            board_id.set(id);
            int adder = board_id.get() == Integer.parseInt(list.get("board_id")) ? 0 : 1;
            long count = lists.stream()
                    .filter(e -> String.valueOf(board_id.get()).equals(e.get("board_id")))
                    .count();
            menu.addComponent(new Label("Available Positions: 1 - "+ (count +adder)));
            FormBuilder fb = new FormBuilder(
                    List.of(new FormField(1, "Position")),
                    (data) -> {
                        Integer pos = (Integer)data.get("Position");
                        if(pos < 1 || pos > count+adder){
                            cancelled.set(false);
                            showWarning(mainWindow, "Position out of bounds.\nAborting operation.", this::showMainMenu);
                        }else {

                            try {
                                listService.moveList(list_id.get(), board_id.get(), pos);
                            } catch (SQLException e) {
                                throw new RuntimeException(e);
                            }
                        }

                    },
                    () -> {
                        if (cancelled.get()) {
                            this.showMainMenu();
                        }
                    }
            );
            menu.addComponent(fb.getPanel());
            mainWindow.setComponent(menu);
        } );
    }

    private void showMoveCard() throws IOException {
        AtomicReference<Integer> list_id = new AtomicReference<>(-1);
        AtomicReference<Integer> card_id = new AtomicReference<>(-1);

        List<Map<String, String>> cards;
        List<Map<String, String>> lists;

        try{
            lists = listService.getAllLists();
        }catch (SQLException e){
            throw new RuntimeException(e);
        }

        showSelectItem(lists, "List", list_id::set);

        try{
            cards = cardService.getCardsForList(list_id.get());
        }catch (SQLException e){
            throw new RuntimeException(e);
        }

        List<Map<String, String>> modified_cards = cards.stream()
        .map(pEntry -> {
            Map<String, String> result = new HashMap<>();
            for (Map.Entry<String, String> e : pEntry.entrySet()) {
                String key = e.getKey();
                if (key.equals("title")) {
                    key = "name";
                }
                result.put(key, e.getValue());
            }
            return result;
        })
        .collect(Collectors.toList());

        showSelectItem(modified_cards, "Card", card_id::set);


        Map<String ,String> card = cards.stream().filter(e -> String.valueOf(card_id.get()).equals(e.get("id"))).findFirst().orElseThrow();


        Panel menu = new Panel(new LinearLayout(Direction.VERTICAL));
        AtomicBoolean cancelled = new AtomicBoolean(true);

        showSelectItem(lists, "Move to list", (id) -> {
            int adder = id == Integer.parseInt(card.get("list_id")) ? 0 : 1;
            long count = cards.stream()
                    .filter(e -> String.valueOf(id).equals(e.get("list_id")))
                    .count();
            menu.addComponent(new Label("Available Positions: 1 - "+ (count +adder)));
            FormBuilder fb = new FormBuilder(
                    List.of(new FormField(1, "Position")),
                    (data) -> {
                        Integer pos = (Integer)data.get("Position");
                        if(pos < 1 || pos > count+adder){
                            cancelled.set(false);
                            showWarning(mainWindow, "Position out of bounds.\nAborting operation.", this::showMainMenu);
                        }else {

                            try {
                                cardService.moveCard(card_id.get(), id, pos);
                            } catch (SQLException e) {
                                throw new RuntimeException(e);
                            }
                        }

                    },
                    () -> {
                        if (cancelled.get()) {
                            this.showMainMenu();
                        }
                    }
            );
            menu.addComponent(fb.getPanel());
            mainWindow.setComponent(menu);
        } );
    }

    private void showDeletePage() {
        // Placeholder for delete functionality
        Panel menu = new Panel(new LinearLayout(Direction.VERTICAL));
        menu.addComponent(new Button("Delete Board", () -> safeRun(this::ShowDeleteBoard)));
        menu.addComponent(new Button("Delete List", () -> safeRun(this::ShowDeleteList)));
        menu.addComponent(new Button("Delete Card", () -> safeRun(this::showDeleteCard)));
        menu.addComponent(new Button("Back", this::showMainMenu));
        mainWindow.setComponent(menu);
    }


    private void ShowDeleteBoard() throws IOException {
        List<Map<String, String>> boards;
        try {
            boards = boardService.getAllBoards();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        AtomicBoolean exit = new AtomicBoolean(false);
        FormBuilder fb = new FormBuilder(
                List.of(
                        new FormField(boards.stream().map(e -> e.get("name")).toList(), "Board")
                ),
                (data) -> {
                    List<Map<String, String>> lists;
                    int count = 0;
                    System.out.println(data);
                    try {
                        lists = listService.getListsForBoard(
                                Integer.parseInt(boards.get((Integer)data.get("Board")).get("id")));

                    }catch (SQLException e){
                        throw new RuntimeException(e);
                    }
                    // warn user about data loss
                    if (!lists.isEmpty()) {
                        for (Map<String, String> list: lists){
                            int cards_in_list = 0;
                            try {
                                System.out.println(list);
                                cards_in_list = cardService.countCardsInList(Integer.parseInt(list.get("id")));
                            }catch (SQLException e){
                                throw new RuntimeException(e);
                            }
                            count += cards_in_list;
                        }

                        BasicWindow popup = new BasicWindow("Warning");
                        Panel warningMenu = new Panel(new LinearLayout(Direction.VERTICAL));
                        warningMenu.addComponent(new Label("Are you sure you want to delete this board?"));
                        warningMenu.addComponent(new Label("This operation will delete "+ count +" cards and the folowing lists"));
                        warningMenu.addComponent(new Label(lists.stream().map(e -> e.get("name")).collect(Collectors.joining("\n"))));
                        Panel buttons = new Panel(new LinearLayout(Direction.HORIZONTAL));

                        buttons.addComponent(new Button("Cancel", () -> {
                            popup.close();
                            exit.set(true);
                            safeRun(this::showDeletePage);
                        }));
                        buttons.addComponent(new Button("Confirm", popup::close));
                        warningMenu.addComponent(buttons);
                        popup.setComponent(warningMenu);
                        textGUI.addWindowAndWait(popup);
                    }

                    // exit here if pressed cancel
                    if (exit.get()) return;
                    Map<String, Object> newData = CheckInput(boards, data, "Board");
                    try {
                        boardService.deleteBoard(
                                Integer.parseInt((String) newData.get("id"))
                        );
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                this::showDeletePage
        );

        mainWindow.setComponent(fb.getPanel());
    }

    private void showDeleteCard() throws IOException {
        AtomicReference<Integer> list_id = new AtomicReference<>(-1);

        List<Map<String, String>> lists;

        try {
            lists = listService.getAllLists();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        showSelectItem(lists, "List", list_id::set);
        if (list_id.get() == -1) {
            return;
        }

        List<Map<String, String>> cards;
        try {
            cards = cardService.getCardsForList(list_id.get());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        if (cards.isEmpty()) {
            showWarning(mainWindow, "No cards in this list", this::showDeletePage);
            return;
        }

        AtomicBoolean exit = new AtomicBoolean(false);
        FormBuilder fb = new FormBuilder(
                List.of(
                        new FormField(cards.stream().map(e -> e.get("title")).toList(), "Card")
                ),
                (data) -> {
                    BasicWindow popup = new BasicWindow("Warning");
                    Panel warningMenu = new Panel(new LinearLayout(Direction.VERTICAL));
                    warningMenu.addComponent(new Label("Are you sure you want to delete this card?"));
                    warningMenu.addComponent(new Label("This action is permanent"));
                    Panel buttons = new Panel(new LinearLayout(Direction.HORIZONTAL));

                    buttons.addComponent(new Button("Cancel", () -> {
                        popup.close();
                        exit.set(true);
                        safeRun(this::showDeletePage);
                    }));
                    buttons.addComponent(new Button("Confirm", popup::close));
                    warningMenu.addComponent(buttons);
                    popup.setComponent(warningMenu);
                    textGUI.addWindowAndWait(popup);

                    // exit here if pressed cancel
                    if (exit.get()) return;
                    Map<String, Object> newData = CheckInput(cards, data, "Card");
                    try {
                        cardService.deleteCard(
                                Integer.parseInt((String) newData.get("id"))
                        );
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                this::showDeletePage
        );

        mainWindow.setComponent(fb.getPanel());
    }

    private void ShowDeleteList() throws IOException {
        AtomicReference<Integer> board_id = new AtomicReference<>(-1);

        List<Map<String, String>> boards;
        List<Map<String, String>> lists;

        try {
            boards = boardService.getAllBoards();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        showSelectItem(boards, "Board", board_id::set);
        if (board_id.get() == -1) {
            return;
        }


        try {
            lists = listService.getListsForBoard(board_id.get());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        if (lists.isEmpty()) {
            showWarning(mainWindow, "No lists in this board", this::showDeletePage);
            return;
        }

        AtomicBoolean exit = new AtomicBoolean(false);
        FormBuilder fb = new FormBuilder(
                List.of(
                        new FormField(lists.stream().map(e -> e.get("name")).toList(), "List")
                ),
                (data) -> {
                    List<Map<String, String>> cards;
                    int count = 0;
                    System.out.println(data);
                    try {
                        cards = cardService.getCardsForList(
                                        Integer.parseInt(lists.get((Integer) data.get("List")).get("id")));
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }

                    // warn user about data loss
                    if (!cards.isEmpty()) {
                        count = cards.size();

                        BasicWindow popup = new BasicWindow("Warning");
                        Panel warningMenu = new Panel(new LinearLayout(Direction.VERTICAL));
                        warningMenu.addComponent(new Label("Are you sure you want to delete this list?"));
                        warningMenu.addComponent(new Label("This operation will delete " + count + " cards"));
                        Panel buttons = new Panel(new LinearLayout(Direction.HORIZONTAL));

                        buttons.addComponent(new Button("Cancel", () -> {
                            popup.close();
                            exit.set(true);
                            safeRun(this::showDeletePage);
                        }));
                        buttons.addComponent(new Button("Confirm", popup::close));
                        warningMenu.addComponent(buttons);
                        popup.setComponent(warningMenu);
                        textGUI.addWindowAndWait(popup);
                    }

                    // exit here if pressed cancel
                    if (exit.get()) return;
                    Map<String, Object> newData = CheckInput(lists, data, "List");
                    try {
                        listService.deleteList(
                                Integer.parseInt((String) newData.get("id"))
                        );
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                this::showDeletePage
        );

        mainWindow.setComponent(fb.getPanel());
    }

    private Map<String, Object> CheckInput(List<Map<String, String>> list, Map<String, Object> newEntry, String idKey) {
        Map<String, Object> processedNewEntry = newEntry.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> entry.getKey().toLowerCase(),
                        Map.Entry::getValue
                ));
        Map<String, String> originalEntry = list.get((int) newEntry.get(idKey));
        return CheckInput(originalEntry, processedNewEntry);
    }

    private Map<String, Object> CheckInput(Map<String, String> original, Map<String, Object> newEntry) {
        List<String> keys = new ArrayList<>(original.keySet());
        Map<String, Object> finalObject = new HashMap<>();
        for (String key : keys) {
            Object value = newEntry.get(key);
            if (value == null) {
                finalObject.put(key, original.get(key));
            } else if (value.toString().isEmpty()) {
                if (value instanceof Integer) {
                    finalObject.put(key, Integer.parseInt(original.get(key)));
                } else if (value instanceof Boolean) {
                    finalObject.put(key, Boolean.parseBoolean(original.get(key)));
                } else {
                    finalObject.put(key, original.get(key));
                }
            } else {
                finalObject.put(key, newEntry.get(key));
            }
        }
        return finalObject;
    }
    private void safeRun(IORunnable r) {
        try {
            r.run();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void run() {
        safeRun(this::Tui);
    }
}
