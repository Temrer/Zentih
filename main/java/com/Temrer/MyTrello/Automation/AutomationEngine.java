package com.Temrer.MyTrello.Automation;

import java.awt.desktop.AppEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class AutomationEngine {
    private final static List<LuaScript> scripts = new ArrayList<>();
    private final LocalAPI api;


    public AutomationEngine(Path scriptsDir, LocalAPI api) {
        this.api = api;

        loadScripts(scriptsDir);
    }


    private void loadScripts(Path dir) {
        try(var stream  = Files.list(dir)){
            stream
                    .filter(p -> p.toString().endsWith(".lua"))
                    .forEach(p -> {
                        try{
                            System.out.println("Loaded script: " + p.getFileName());
                            scripts.add(new LuaScript(
                                    p.getFileName().toString(),
                                    Files.readString(p)
                            ));
                        }catch (IOException e){
                            e.printStackTrace();
                        }
                    });
        }catch (IOException e){
            e.printStackTrace();
        }
    }


    public void onEvent(EventContext event){
        for(LuaScript script : scripts){
            script.execute(api, event);
        }
    }
}
