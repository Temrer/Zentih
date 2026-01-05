package com.Temrer.MyTrello.Automation;

import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaValue;

public class LuaScript {
    private final String name;
    private final String source;

    public LuaScript(String name, String source) {
        this.name = name;
        this.source = source;
    }

    public void execute(LocalAPI api, EventContext event) {
        try{
            Globals globals = LuaSandbox.create(api, event);
            LuaValue chunk = globals.load(source);
            chunk.call();
        }catch (Exception e){
            System.err.println("Lua Script failed " + name);
            e.printStackTrace();
        }
    }
}
