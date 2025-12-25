package com.Temrer.MyTrello.View.Console.Lantern;

import com.Temrer.MyTrello.View.Console.DbUtils;
import com.Temrer.MyTrello.data.Database;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.Terminal;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

public class TMenu implements Runnable {
    Terminal terminal;
    Screen screen;
    WindowBasedTextGUI textGUI;
    BasicWindow mainWindow;
    
    public TMenu(Terminal terminal) {
        this.terminal = terminal;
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
        BasicWindow window = new BasicWindow("Create Board");
        
        FormBuilder fb = new FormBuilder(
                List.of(new FormField("", "Name")),
                (data) -> {
                    try {
                        Database.initBoard((String) data.get("Name"));
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                this::showCreatePage
        );
        
        window.setComponent(fb.getPanel());
        textGUI.addWindowAndWait(window);
    }

    public void showCreateList() throws IOException {
        BasicWindow window = new BasicWindow("Create List");
        
        List<Map<String, String>> boards;
        try {
            boards = DbUtils.fetchTable("SELECT * FROM boards", Database.getConnection());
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
                        Database.initList(
                                Integer.parseInt(boards.get((int) data.get("Board")).get("id")),
                                (String) data.get("Name"));
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                this::showCreatePage
        );
        
        window.setComponent(fb.getPanel());
        textGUI.addWindowAndWait(window);
    }

    public void showCreateCard() throws IOException {
        BasicWindow window = new BasicWindow("Create Card");
        
        List<Map<String, String>> lists;
        try {
            lists = DbUtils.fetchTable("SELECT id, name FROM lists", Database.getConnection());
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
                        Database.initCard(
                                Integer.parseInt(lists.get((int) data.get("List")).get("id")),
                                (String) data.get("Name"),
                                (String) data.get("Description"));
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                },
                this::showCreatePage
        );
        
        window.setComponent(fb.getPanel());
        textGUI.addWindowAndWait(window);
    }

    private void showModifyPage() {
        Panel menu = new Panel(new LinearLayout(Direction.VERTICAL));
        menu.addComponent(new Label("Modify Page"));
        menu.addComponent(new Button("Modify Board", () -> safeRun(this::showModifyBoard)));
        menu.addComponent(new Button("Modify List", () -> safeRun(this::showModifyList)));
        menu.addComponent(new Button("Modify Card", () -> safeRun(this::showSelectList)));
        menu.addComponent(new Button("Back", this::showMainMenu));
        
        mainWindow.setComponent(menu);
    }

    public void showModifyBoard() throws IOException {
        List<Map<String, String>> boards;
        try {
            boards = DbUtils.fetchTable("SELECT * FROM boards", Database.getConnection());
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
                    Database.updateBoard(
                            Integer.parseInt((String) newData.get("id")),
                            (String) newData.get("name")
                    );
                },
                this::showModifyPage
        );
        
        mainWindow.setComponent(fb.getPanel());
    }

    public void showModifyList() throws IOException {
        List<Map<String, String>> lists;
        try {
            lists = DbUtils.fetchTable("SELECT * FROM lists", Database.getConnection());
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
                    Database.updateList(
                            Integer.parseInt((String) newData.get("id")),
                            (String) newData.get("name")
                    );
                },
                this::showModifyPage
        );
        
        mainWindow.setComponent(fb.getPanel());
    }

    public void showSelectList() throws IOException {
        BasicWindow window = new BasicWindow("Modify Card");
        
        List<Map<String, String>> lists;
        try {
            lists = DbUtils.fetchTable("SELECT * FROM lists", Database.getConnection());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        
        AtomicReference<Integer> list_id = new AtomicReference<>(-1);
        
        FormBuilder fb = new FormBuilder(
                List.of(new FormField(lists.stream().map(e -> e.get("name")).toList(), "List")),
                (data) -> {
                    list_id.set(Integer.parseInt(lists.get((int) data.get("List")).get("id")));
                    window.close();
                },
                window::close
        );
        
        window.setComponent(fb.getPanel());
        textGUI.addWindowAndWait(window);

        System.out.println(list_id.get());
        if (list_id.get() != -1) {
            showModifyCard(list_id.get());
        }
    }

    public void showModifyCard(Integer list_id) throws IOException {
        List<Map<String, String>> cards;
        try {
            cards = DbUtils.fetchTable("SELECT * FROM cards WHERE list_id = " + list_id, Database.getConnection());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        System.out.println(cards);
        
        if (cards.isEmpty()) {
            showWarning(mainWindow, "No cards in this list");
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
                    Database.updateCard(
                            Integer.parseInt((String) newData.get("id")),
                            (String) newData.get("title"),
                            (String) newData.get("description")
                    );
                },
                this::showModifyPage
        );

        System.out.println("Created Form");
        mainWindow.setComponent(fb.getPanel());
    }

    private void showWarning(BasicWindow window, String message) {
        Panel menu = new Panel(new LinearLayout(Direction.VERTICAL));
        menu.addComponent(new Label(message));
        menu.addComponent(new Button("Confirm", this::showModifyPage));
        window.setComponent(menu);
    }

    private void showMovePage() {
        // Placeholder for move functionality
        Panel menu = new Panel(new LinearLayout(Direction.VERTICAL));
        menu.addComponent(new Label("Move Page (Not Implemented)"));
        menu.addComponent(new Button("Back", this::showMainMenu));
        mainWindow.setComponent(menu);
    }

    private void showDeletePage() {
        // Placeholder for delete functionality
        Panel menu = new Panel(new LinearLayout(Direction.VERTICAL));
        menu.addComponent(new Label("Delete Page (Not Implemented)"));
        menu.addComponent(new Button("Back", this::showMainMenu));
        mainWindow.setComponent(menu);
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
                switch (value) {
                    case Integer i -> finalObject.put(key, Integer.parseInt(original.get(key)));
                    case Boolean b -> finalObject.put(key, Boolean.parseBoolean(original.get(key)));
                    default -> finalObject.put(key, original.get(key));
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
