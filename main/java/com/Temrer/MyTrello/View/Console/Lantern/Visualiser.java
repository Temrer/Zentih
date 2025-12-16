package com.Temrer.MyTrello.View.Console.Lantern;

import com.Temrer.MyTrello.View.Console.DbUtils;
import com.Temrer.MyTrello.data.Database;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.Terminal;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.function.Consumer;

public class Visualiser implements Runnable {
    Terminal terminal;
    List<Map<String, String>> boards;
    List<Map<String, String>> lists;
    List<Map<String, String>> cards;
    BlockingQueue<UiSignal> sigQueue;
    WindowBasedTextGUI textGUI;

    Integer selectedBoardId = -1;
    Integer selectedListId = -1;


    Panel left;
    Panel right;
    Panel viewPanel;

    public Visualiser(Terminal terminal, BlockingQueue<UiSignal> sigQueue){
        this.terminal = terminal;
        this.sigQueue = sigQueue;
    }

    public void refresh() {
        try {
            boards = DbUtils.fetchTable("SELECT * FROM boards", Database.getConnection());
            lists = DbUtils.fetchTable("SELECT * FROM lists", Database.getConnection());
            cards = DbUtils.fetchTable("SELECT * FROM cards", Database.getConnection());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        draw(this.selectedBoardId, this.selectedListId);
    }

    public void Tui() throws IOException {
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();

        textGUI = new MultiWindowTextGUI(screen);

        BasicWindow window = new BasicWindow("Visualizer");
//        window.setHints(List.of(Window.Hint.FULL_SCREEN));

        Panel core = new Panel(new LinearLayout(Direction.HORIZONTAL));
        left = new Panel(new LinearLayout(Direction.VERTICAL));
        right = new Panel(new LinearLayout(Direction.VERTICAL));
        viewPanel = new Panel(new LinearLayout(Direction.VERTICAL));

        core.addComponent(left);
        core.addComponent(right);
        core.addComponent(viewPanel);

        refresh();
        this.selectedBoardId = boards.isEmpty() ? -1 : Integer.parseInt(boards.getFirst().get("id"));
        this.selectedListId = calculateSelectedListId(this.selectedBoardId);

        draw(this.selectedBoardId, this.selectedListId);






        window.setComponent(core);

        initListener();

        textGUI.addWindowAndWait(window);
    }

    private int calculateSelectedListId(int selectedBoardId){
        if (selectedBoardId == -1) return -1;
        if (lists.isEmpty()) return -1;
        Map<String, String> firstList =  lists.stream()
                .filter(l -> l.get("board_id").equals(selectedBoardId + ""))
                .min(Comparator.comparing(l ->l.get("position")))
                .orElse(null);
        return firstList == null ? -1 : Integer.parseInt(firstList.get("id"));

    }

    private void populate(Panel panel, List<Map<String, String>> list, Consumer<Integer> callback) {
        if (list.isEmpty()) return;
        for (Map<String, String> row : list) {
            panel.addComponent(new Button(row.get("name"), () ->{
                System.out.println(row.get("name"));
                if (callback != null) callback.accept(Integer.parseInt(row.get("id")));
            }));
        }
    }

    private void selectBoard(Integer id){
        this.selectedBoardId = id;
        this.selectedListId = calculateSelectedListId(id);
        draw(id, this.selectedListId);
    }


    private void selectList(Integer id){
        this.selectedListId = id;
        populateCards(id);
    }

    private void populateCards(Integer listId){
        viewPanel.removeAllComponents();
        List<Map<String, String>> cards = this.cards.stream()
                .filter(c -> c.get("list_id").equals(listId.toString()))
                .sorted(Comparator.comparing(map -> Integer.parseInt(map.get("position"))))
                .toList();
        if (cards.isEmpty()) return;
        for (Map<String, String> card : cards) {
            viewPanel.addComponent(new Label(card.get("title")));
        }
    }


    private void draw(Integer boardID, Integer listId){
        System.out.println("Refreshing");
        System.out.println(boardID + " // " + listId);
        left.removeAllComponents();
        right.removeAllComponents();
        viewPanel.removeAllComponents();

        List<Map<String, String>> flists = lists.stream()
                .filter(l -> l.get("board_id").equals(boardID.toString()))
                .sorted(Comparator.comparing(l->Integer.parseInt(l.get("position"))))
                .toList();
        populate(left, boards, this::selectBoard);
        populate(right, flists, this::selectList);
        populateCards(listId);

    }


    public void run(){
        safeRun(this::Tui);
    }
    private void safeRun(IORunnable r) {
        try {
            r.run();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void initListener() {
        Thread listener = new Thread(
                () -> {
                    while (true) {
                        UiSignal signal = sigQueue.poll();
                        if (signal == null) continue;
                        switch (signal) {
                            case REFRESH ->  textGUI.getGUIThread().invokeLater(this::refresh);
                        }
                    }
                }
        , "signal-listener");

        listener.setDaemon(true);
        listener.start();
    }

}
