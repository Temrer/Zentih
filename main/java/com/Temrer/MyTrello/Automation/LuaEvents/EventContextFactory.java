package com.Temrer.MyTrello.Automation.LuaEvents;

import com.Temrer.MyTrello.Automation.EventContext;

import java.awt.desktop.AppEvent;

public class EventContextFactory {
    public static EventContext fire(String eventName, EventContext context) {
        return context;
    }
}
