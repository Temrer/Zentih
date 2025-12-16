package com.Temrer.MyTrello.View.Console.Lantern;

import com.Temrer.MyTrello.View.Console.DbUtils;
import com.Temrer.MyTrello.data.Database;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.Terminal;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicReference;


public class TMenu implements Runnable {
    Terminal terminal;
    BlockingQueue<UiSignal> sigQueue;
    public TMenu(Terminal terminal, BlockingQueue<UiSignal> sigQueue){
        this.terminal = terminal;
        this.sigQueue = sigQueue;
    }

    public void Tui() throws IOException {
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();

        WindowBasedTextGUI textGUI = new MultiWindowTextGUI(screen);

        BasicWindow window = new BasicWindow("Lanterna");
        window.setHints(List.of(Window.Hint.FULL_SCREEN));
        Panel menu = new Panel(new LinearLayout(Direction.VERTICAL));

        menu.addComponent(new Label("Menu"));
        menu.addComponent(new Button("Create", () -> safeRun(this::CreatePage)));
        menu.addComponent(new Button("Modify"));
        menu.addComponent(new Button("Move"));
        menu.addComponent(new Button("Delete"));




        window.setComponent(menu);
        textGUI.addWindowAndWait(window);
    }

    private void safeRun(IORunnable r) {
        try {
            r.run();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void CreatePage() throws IOException {
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();

        WindowBasedTextGUI textGUI = new MultiWindowTextGUI(screen);

        BasicWindow window = new BasicWindow("Create Page");
        window.setHints(List.of(Window.Hint.FULL_SCREEN));
        Panel menu = new Panel(new LinearLayout(Direction.VERTICAL));
        menu.addComponent(new Label("Create Page"));
        menu.addComponent(new Button("Create Board", () -> safeRun(this::CreateBoard)));
        menu.addComponent(new Button("Create List", () -> safeRun(this::CreateList)));
        menu.addComponent(new Button("Create Card", () -> safeRun(this::CreateCard)));
        menu.addComponent(new Button("Back", () -> safeRun(this::Tui)));
        window.setComponent(menu);
        textGUI.addWindowAndWait(window);
    }

    public void CreateBoard() throws IOException {
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();

        WindowBasedTextGUI textGUI = new MultiWindowTextGUI(screen);

        BasicWindow window = new BasicWindow("Create Board");


        FormBuilder fb = new FormBuilder(
                List.of(
                        new FormField("", "Name")
                ),
                (data) -> {
                    try {
                        Database.initBoard((String) data.get("Name"));
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    safeRun(this::Tui);
                },
                ()-> safeRun(this::Tui),
                sigQueue
        );


        window.setComponent(fb.getPanel());
        textGUI.addWindowAndWait(window);
    }


    public void CreateList() throws IOException {
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();
        WindowBasedTextGUI textGUI = new MultiWindowTextGUI(screen);
        BasicWindow window = new BasicWindow("Create List");

        List<Map<String, String>> boards;
        try {
            boards = DbUtils.fetchTable("SELECT * FROM boards", Database.getConnection());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


        FormBuilder fb = new FormBuilder(
                List.of(
                        new FormField(boards.stream().map(e->e.get("name")).toList() , "Board"),
                        new FormField("", "Name")
                ),
                (data) -> {
                    try {
                        Database.initList(
                                Integer.parseInt(boards.get((int)data.get("Board")).get("id")),
                                (String) data.get("Name"));
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    safeRun(this::Tui);
                },
                ()-> safeRun(this::Tui),
                sigQueue
        );


        window.setComponent(fb.getPanel());
        textGUI.addWindowAndWait(window);
    }

    public void CreateCard() throws IOException {
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();
        WindowBasedTextGUI textGUI = new MultiWindowTextGUI(screen);
        BasicWindow window = new BasicWindow("Create List");

        List<Map<String, String>> lists;
        try {
            lists = DbUtils.fetchTable("SELECT id, name FROM lists", Database.getConnection());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


        FormBuilder fb = new FormBuilder(
                List.of(
                        new FormField(lists.stream().map(e->e.get("name")).toList() , "List"),
                        new FormField("", "Name"),
                        new FormField("", "Description")
                ),
                (data) -> {
                    System.out.println(data);

                    System.out.println(lists.get((int)data.get("List")));
                    try {
                        Database.initCard(
                                Integer.parseInt(lists.get((int)data.get("List")).get("id")),
                                (String) data.get("Name"),
                                (String) data.get("Description"));
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    safeRun(this::Tui);
                },
                ()-> safeRun(this::Tui),
                sigQueue
        );


        window.setComponent(fb.getPanel());
        textGUI.addWindowAndWait(window);
    }


    public void run(){
        safeRun(this::Tui);
    }


}
