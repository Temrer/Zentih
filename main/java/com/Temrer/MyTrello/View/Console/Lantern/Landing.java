package com.Temrer.MyTrello.View.Console.Lantern;

import java.awt.*;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import com.Temrer.MyTrello.Automation.AutomationEngine;
import com.Temrer.MyTrello.Automation.EventContext;
import com.Temrer.MyTrello.Automation.LocalAPI;
import com.Temrer.MyTrello.Repository.Repository;
import com.Temrer.MyTrello.Service.BoardService;
import com.Temrer.MyTrello.Service.CardService;
import com.Temrer.MyTrello.Service.ListService;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import com.googlecode.lanterna.terminal.swing.SwingTerminalFontConfiguration;
import com.googlecode.lanterna.terminal.swing.SwingTerminalFrame;

public class Landing {
    Terminal menuT;
    Terminal dbT;
    BlockingQueue<UiSignal> sigQueue = new LinkedBlockingQueue<>(1);

    Repository repository;
    public Landing() {

        repository = new Repository();
        LocalAPI api = new LocalAPI(
                new CardService(repository),
                new ListService(repository),
                new BoardService(repository)
        );
        AutomationEngine automationEngine = new AutomationEngine(Paths.get("scripts"), api);
        var a = new EventContext("CARD_MOVED", 101, 2, 3);
        automationEngine.onEvent(a);
        System.out.println(a);
        try {
            DefaultTerminalFactory factory = new DefaultTerminalFactory();
            Font myFont = new Font("Monospaced", Font.PLAIN, 20);

            // 3. Apply the font to the factory
            factory.setTerminalEmulatorFontConfiguration(
                    SwingTerminalFontConfiguration.newInstance(myFont));
            menuT = factory.createTerminal();
            dbT   = factory.createTerminal();

            positionSideBySide(menuT, dbT);
        }catch (IOException e) {e.printStackTrace();}
        TMenu menu = new TMenu(menuT, repository, automationEngine);
        Visualiser vis = new Visualiser(dbT, repository);

        WindowManager wm = new DefaultWindowManager();

        ExecutorService executor = Executors.newFixedThreadPool(3);
        executor.submit(menu);
        executor.submit(vis);
        executor.submit(vis::initListener);

        executor.shutdown();
    }


    private void positionSideBySide(Terminal leftTerm, Terminal rightTerm) {
        // We check if these are actual Desktop windows (Swing Frames)
        if (leftTerm instanceof SwingTerminalFrame && rightTerm instanceof SwingTerminalFrame) {

            SwingTerminalFrame leftFrame = (SwingTerminalFrame) leftTerm;
            SwingTerminalFrame rightFrame = (SwingTerminalFrame) rightTerm;

            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            int width = screenSize.width;
            int height = screenSize.height;

            // Move Menu to Left
            leftFrame.setLocation(0, 0);

            // Move Visualiser to Right (Start at middle of screen)
            rightFrame.setLocation(width / 2, 0);
        }
    }

}
