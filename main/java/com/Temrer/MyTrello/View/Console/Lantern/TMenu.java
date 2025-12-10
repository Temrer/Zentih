package com.Temrer.MyTrello.View.Console.Lantern;

import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.Terminal;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class TMenu {
    Terminal terminal;
    public TMenu(Terminal terminal){
        this.terminal = terminal;
    }

    public void Tui() throws IOException {
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();

        WindowBasedTextGUI textGUI = new MultiWindowTextGUI(screen);

        BasicWindow window = new BasicWindow("Lanterna");
        window.setHints(List.of(Window.Hint.FULL_SCREEN));
        Panel menu = new Panel(new LinearLayout(Direction.VERTICAL));

        menu.addComponent(new Label("Menu"));
        menu.addComponent(new Button("Create"));
        menu.addComponent(new Button("Modify"));
        menu.addComponent(new Button("Move"));
        menu.addComponent(new Button("Delete"));




        window.setComponent(menu);
        textGUI.addWindowAndWait(window);
    }

    public void run(){
        try {Tui();} catch (IOException e) {e.printStackTrace();}
    }


}
