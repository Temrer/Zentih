package com.Temrer.MyTrello.View.Console;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class TextMenu {
    private final Map<String, Command> commands;
    
    public TextMenu() {
        commands = new HashMap<>();
    }
    
    public void addCommand(Command c) {
        commands.put(c.getKey(), c);
    }
    
    private void printMenu() {
        System.out.println("\n=== Interpreter Menu ===");
        commands.values().stream()
                .sorted(Comparator.comparingInt(c -> Integer.parseInt(c.getKey())))
                .forEach(com -> {
                    String line = String.format("%4s : %s", com.getKey(), com.getDescription());
                    System.out.println(line);
                });    }
    
    public void show() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            printMenu();
            System.out.print("Input the option: ");
            String key = scanner.nextLine();
            
            Command com = commands.get(key);
            if (com == null) {
                System.out.println("Invalid option");
                continue;
            }
            if (com instanceof ReturnCommand)
                return;
            
            com.execute();
        }
    }
}
