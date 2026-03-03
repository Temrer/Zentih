package com.Temrer.MyTrello;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import com.Temrer.MyTrello.Automation.AutomationEngine;
import com.Temrer.MyTrello.Automation.LocalAPI;
import com.Temrer.MyTrello.Automation.SystemAPI;
import com.Temrer.MyTrello.Repository.Repository;
import com.Temrer.MyTrello.Service.BoardService;
import com.Temrer.MyTrello.Service.CardService;
import com.Temrer.MyTrello.Service.JavaFxUiService;
import com.Temrer.MyTrello.Service.ListService;
import com.Temrer.MyTrello.Themes.Theme;
import com.Temrer.MyTrello.Themes.ThemeManager;
import com.Temrer.MyTrello.View.GUI.Components.ButtonComponent;
import com.Temrer.MyTrello.View.GUI.MainWindow;
import com.Temrer.MyTrello.View.GUI.StaticServices;
import com.Temrer.MyTrello.data.Database;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;

public class GUI extends Application {
    private Connection database;
    protected BoardService boardService;
    protected CardService cardService;
    protected ListService listService;
    protected JavaFxUiService uiService;
    protected Repository repository;

    @Override
    public void start(Stage stage) {
        try {
            backend();
            System.out.println("Connected to database");
        }catch (SQLException e){
            System.out.println("Error connecting to database");
            System.out.println(e);
        }
        Label label = new Label("Hello JavaFX!");
        ButtonComponent btn = new ButtonComponent("TestButton");
        btn.getStyleClass().add("button-variant");
        MainWindow root = new MainWindow(true, true);
        root.setId("root");




        // Create scene using the layout as root
        Scene scene = new Scene(root);


        ThemeManager.applyTheme(scene, Theme.LIGHT);
        stage.setMinWidth(600);
        stage.setMinHeight(300);
        stage.setScene(scene);
        stage.setTitle("Organiser");
        stage.show();


    }

    private void backend() throws SQLException {
        database = Database.getConnection();
        repository = new Repository();
        uiService = new JavaFxUiService();
        LocalAPI api = new LocalAPI(
                new CardService(repository),
                new ListService(repository),
                new BoardService(repository),
                uiService
        );
        SystemAPI sysApi = new SystemAPI();
        AutomationEngine automationEngine = new AutomationEngine(Paths.get("scripts"), api, sysApi);
        boardService = new BoardService(repository, automationEngine);
        listService = new ListService(repository, automationEngine);
        cardService = new CardService(repository, automationEngine);
        StaticServices.init(boardService, cardService, listService, uiService);
    }

    static void main(String[] args) {
        launch(args);
    }
}