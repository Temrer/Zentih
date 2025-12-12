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
import java.util.function.Consumer;

public class Visualiser implements Runnable {
    Terminal terminal;
    List<Map<String, String>> boards;
    List<Map<String, String>> lists;
    List<Map<String, String>> cards;

    Integer selectedBoardId = -1;
    Integer selectedListId = -1;


    Panel left;
    Panel right;
    Panel viewPanel;

    public Visualiser(Terminal terminal){
        this.terminal = terminal;
    }

    public void refresh() {
        try {
            boards = DbUtils.fetchTable("SELECT * FROM boards", Database.getConnection());
            lists = DbUtils.fetchTable("SELECT * FROM lists", Database.getConnection());
            cards = DbUtils.fetchTable("SELECT * FROM cards", Database.getConnection());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void Tui() throws IOException {
        refresh();
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();

        WindowBasedTextGUI textGUI = new MultiWindowTextGUI(screen);

        BasicWindow window = new BasicWindow("Visualizer");
//        window.setHints(List.of(Window.Hint.FULL_SCREEN));

        Panel core = new Panel(new LinearLayout(Direction.HORIZONTAL));
        left = new Panel(new LinearLayout(Direction.VERTICAL));
        right = new Panel(new LinearLayout(Direction.VERTICAL));
        viewPanel = new Panel(new LinearLayout(Direction.VERTICAL));

        core.addComponent(left);
        core.addComponent(right);
        core.addComponent(viewPanel);

        this.selectedBoardId = boards.isEmpty() ? -1 : Integer.parseInt(boards.getFirst().get("id"));
        if (selectedBoardId != -1){

        }
        this.selectedListId = selectedBoardId == -1 ||



        draw( bid, lid );



        window.setComponent(core);

        textGUI.addWindowAndWait(window);
    }

    private void populate(Panel panel, List<Map<String, String>> list, Consumer<Integer> callback) {
        System.out.println(this.SelectedBoard);
        System.out.println(this.SelectedList);

        if (list.isEmpty()) return;
        for (Map<String, String> row : list) {
            panel.addComponent(new Button(row.get("name"), () ->{
                System.out.println(row.get("name"));
                if (callback != null) callback.accept(Integer.parseInt(row.get("id")));
            }));
        }
    }

    private void selectBoard(Integer id){

    }

    private void populateLists(Integer id){
        right.removeAllComponents();
        viewPanel.removeAllComponents();
        List<Map<String,String>> flists = lists.stream()
                .filter(l -> l.get("board_id").equals(id.toString()))
                .sorted(Comparator.comparing(map -> Integer.parseInt(map.get("position"))))
                .toList();
        if (flists.isEmpty()) return;
        populate(right, flists, this::selectList);
    }

    private void selectList(Integer id){
        this.SelectedList = lists.stream().filter(l -> l.get("id").equals(id.toString())).findFirst().orElse(null);
        System.out.println(this.SelectedList);
        System.out.println("SKDLA");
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
        populate(left, boards, this::selectBoard);
        populateLists(boardID);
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

}
