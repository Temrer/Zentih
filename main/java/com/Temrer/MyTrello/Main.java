package com.Temrer.MyTrello;

import com.Temrer.MyTrello.View.Console.ConsoleGui;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        System.out.println("Choose interface:");
        System.out.println("1. Console");
        System.out.println("2. JavaFX GUI");

        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine();

        if (choice.equals("1")) {
            // Launch console
            ConsoleGui gui = new ConsoleGui();
            gui.mainLoop();
        } else if (choice.equals("2")) {
            // Launch GUI
            GUI.launch();
        } else {
            System.out.println("Invalid choice.");
        }
    }
}
