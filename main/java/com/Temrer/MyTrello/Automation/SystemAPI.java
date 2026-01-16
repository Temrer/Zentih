package com.Temrer.MyTrello.Automation;

import com.Temrer.MyTrello.Automation.LuaEvents.EventContext;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.jse.CoerceJavaToLua;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SystemAPI {
    //stores subscribed functions
    private final Map<String, List<LuaValue>> listeners = new HashMap<>();

    public void on(String eventName, LuaValue listener) {
        listeners.computeIfAbsent(eventName, k -> new ArrayList<>()).add(listener);
    }

    public void trigger(String eventName, EventContext event) {
        List<LuaValue> listeners = this.listeners.get(eventName);
        if(listeners != null){
            for (LuaValue func : new ArrayList<>(listeners)) {
                try {
                    func.call(CoerceJavaToLua.coerce(event));
                } catch (Exception e) {
                    System.err.println("[x]Listener error: " + e.getMessage());
                }
            }
        }
    }
}
