package com.Temrer.MyTrello.Automation;

import com.Temrer.MyTrello.Automation.LuaEvents.EventContext;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class AutomationEngine {
    private final static List<LuaScript> scripts = new ArrayList<>();
    private final LocalAPI api;
    private final SystemAPI system;


    public AutomationEngine(Path scriptsDir, LocalAPI api, SystemAPI system) {
        this.api = api;
        this.system = system;

        loadScripts(scriptsDir);
    }


    private void loadScripts(Path dir) {
        try(var stream  = Files.list(dir)){
            stream
                    .filter(p -> p.toString().endsWith(".lua"))
                    .forEach(p -> {
                        try{
                            System.out.println("Loaded script: " + p.getFileName());
                            LuaScript script = new LuaScript(
                                    p.getFileName().toString(),
                                    Files.readString(p));
                            scripts.add(script);
                            script.execute(this.api, this.system);

                        }catch (IOException e){
                            e.printStackTrace();
                        }
                    });
        }catch (IOException e){
            e.printStackTrace();
        }
    }

    public void handleEvent(String type, EventContext context) {
        // Synchronized because Lua Globals are not thread-safe
        system.trigger(type, context);
    }

    public void onEvent(EventContext event){
        handleEvent(event.eventName, event);
    }
}
