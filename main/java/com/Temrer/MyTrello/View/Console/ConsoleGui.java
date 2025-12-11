package com.Temrer.MyTrello.View.Console;

import com.Temrer.MyTrello.View.Console.Lantern.Landing;
import com.Temrer.MyTrello.data.Database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsoleGui {
    private Connection database;
    private Scanner in;
    private Landing landing;

    public ConsoleGui(){
        try {
            init();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void init() throws SQLException {
        database = Database.getConnection();// do not remove or crash
        in = new Scanner(System.in);
        landing = new Landing();
    }

    public void selector(){
        TextMenu menu = new TextMenu();


        menu.addCommand(new ExitCommand("0", "Exit Application"));
//        menu.addCommand(new TComm("1", "Use UI", Landing::safeTui));
        menu.addCommand(new TComm("2", "Use Console", this::mainLoop));

        menu.show();
    }


    public void mainLoop(){
        TextMenu menu = new TextMenu();

        menu.addCommand(new ReturnCommand("0", "Exit Application"));

        menu.addCommand(new TComm("1", "Show the Database", this::viewDatabase));
        menu.addCommand(new TComm("1945", "Reset DB", Database::resetDb));
        menu.addCommand(new TComm("2", "Add Board", this::createBoard));
        menu.addCommand(new TComm("3", "Add List", this::createList));
        menu.addCommand(new TComm("4", "Add Card", this::createCard));
        menu.addCommand(new TComm("5", "Modify Board", this::modifyBoard));
        menu.addCommand(new TComm("6", "Modify List", this::modifyList));
        menu.addCommand(new TComm("7", "Modify Card", this::modifyCard));
        menu.addCommand(new TComm("8", "Move Card", this::moveCard));
        menu.addCommand(new TComm("9", "Move List", this::moveList));
        menu.addCommand(new TComm("10", "Delete Card", this::deleteCard));
        menu.addCommand(new TComm("11", "Delete List", this::deleteList));
        menu.addCommand(new TComm("12", "Delete Board", this::deleteBoard));


        menu.show();
    }



    private void viewDatabase() {
        try {
            DbUtils.printTable(DbUtils.fetchTable("Select * FROM boards", database), System.out);
            DbUtils.printTable(DbUtils.fetchTable("Select * FROM lists", database), System.out);
            DbUtils.printTable(DbUtils.fetchTable("Select * FROM cards", database), System.out);
        }catch (SQLException e){
            System.out.println(e);
        }
    }

    private void createList() {
        System.out.print("Enter list name: ");
        String listName = in.nextLine();
        System.out.print("Enter board id: ");
        String boardID = in.nextLine();
        try {
            Database.initList(Integer.parseInt(boardID), listName);
        }catch (SQLException e){
            System.out.println(e);
        }
    }

    private void createBoard() {
        System.out.print("Enter board name: ");
        String boardName = in.nextLine();
        try {
            Database.initBoard(boardName);
        }catch (SQLException e){
            System.out.println(e);
        }
    }


    private void createCard() {
        System.out.print("Enter List ID: ");
        String listID = in.nextLine();
        System.out.print("Enter card name: ");
        String cardName = in.nextLine();
        System.out.print("Enter card description: ");
        String cardDescription = in.nextLine();
        try{
            Database.initCard(
                    Integer.parseInt(listID),
                    cardName,
                    cardDescription
            );
        }catch (SQLException e){
            System.out.println(e);
        }
    }

    private void modifyBoard() {
        System.out.print("Enter board id: ");
        String boardID = in.nextLine();
        System.out.print("Enter board name: ");
        String boardName = in.nextLine();
        Database.updateBoard(Integer.parseInt(boardID), boardName);
    }

    private void modifyList() {
        System.out.print("Enter list id: ");
        String listID = in.nextLine();
        System.out.print("Enter list name: ");
        String listName = in.nextLine();
        Database.updateList(Integer.parseInt(listID), listName);
    }

    private void modifyCard() {
        System.out.print("Enter card id: ");
        String cardID = in.nextLine();
        System.out.print("Enter card name: ");
        String cardName = in.nextLine();
        System.out.print("Enter card description: ");
        String cardDescription = in.nextLine();
        Database.updateCard(Integer.parseInt(cardID), cardName, cardDescription);
    }

    private void moveCard() {
        System.out.print("Enter Card id: ");
        String cardId = in.nextLine();
        System.out.print("Move to list id: ");
        String listId = in.nextLine();
        System.out.print("Move to position: ");
        String pos = in.nextLine();
        try {
            Database.moveItem(
                    DbObjectTypes.CARD,
                    Integer.parseInt(cardId),
                    Integer.parseInt(listId),
                    Integer.parseInt(pos));
        }catch (SQLException e){
            System.err.println(e);
        }
    }


    private void moveList() {
        //listId BoardId Position
        System.out.print("Enter list id: ");
        String listId = in.nextLine();
        System.out.print("Move to Board id: ");
        String boardId = in.nextLine();
        System.out.print("Move to position: ");
        String pos = in.nextLine();

        try{
            Database.moveItem(
                    DbObjectTypes.LIST,
                    Integer.parseInt(listId),
                    Integer.parseInt(boardId),
                    Integer.parseInt(pos)
            );
        }catch (SQLException e){
            System.err.println(e);
        }

    }

    private void deleteItem(DbObjectTypes type) {
        System.out.print("Enter "+ type +" id: ");
        String id = in.nextLine();
        try {
            Database.deleteItem(type, Integer.parseInt(id));
        }catch (SQLException e){
            System.err.println(e);
        }
    }


    private void  deleteList() {
        deleteItem(DbObjectTypes.LIST);
    }

    private void  deleteCard() {
        deleteItem(DbObjectTypes.CARD);
    }

    private void  deleteBoard() {
        deleteItem(DbObjectTypes.BOARD);
    }






}
