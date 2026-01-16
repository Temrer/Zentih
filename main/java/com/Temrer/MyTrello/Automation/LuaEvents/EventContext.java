package com.Temrer.MyTrello.Automation.LuaEvents;

public class EventContext{
    public final String eventName;

    public EventContext(String eventName) {
        this.eventName = eventName;
    }

    @Override
    public String toString() {
        return "[EVENT] "+ eventName;
    }
}
