package com.Temrer.MyTrello.View.Console.Lantern;

import java.awt.*;
import java.io.IOException;

import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import com.googlecode.lanterna.terminal.swing.SwingTerminalFontConfiguration;

public class Landing {
    Terminal menuT;
    Terminal dbT;
    public Landing() {
        try {
            DefaultTerminalFactory factory = new DefaultTerminalFactory();
            Font myFont = new Font("Monospaced", Font.PLAIN, 20);

            // 3. Apply the font to the factory
            factory.setTerminalEmulatorFontConfiguration(
                    SwingTerminalFontConfiguration.newInstance(myFont));
            menuT = factory.createTerminal();
            dbT   = factory.createTerminal();
        }catch (IOException e) {e.printStackTrace();}
        TMenu menu = new TMenu(menuT);

        menu.run();
    }


}
