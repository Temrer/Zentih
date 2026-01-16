package com.Temrer.MyTrello.Automation;

import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.*;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;
import org.luaj.vm2.lib.jse.JsePlatform;

public class LuaSandbox {
    public static Globals create(LocalAPI api, SystemAPI system){
        Globals globals = JsePlatform.standardGlobals();

        // 2. 🔒 SECURE: Manually remove the libraries you don't want
        globals.set("os", LuaValue.NIL);       // No operating system access
        globals.set("io", LuaValue.NIL);       // No file access
        globals.set("luajava", LuaValue.NIL);  // No raw Java reflection (prevents hacking your JVM)
        globals.set("debug", LuaValue.NIL);    // No debug hooks

        // DO NOT load:
        // io, os, debug, coroutine


        globals.set("print", new OneArgFunction() {
            @Override
            public LuaValue call(LuaValue arg) {
                System.out.println("[Lua] " + arg.tojstring());
                return LuaValue.NIL;
            }
        });

        globals.set("system", CoerceJavaToLua.coerce(system));
        globals.set("api", CoerceJavaToLua.coerce(api));

        return globals;
    }
}
