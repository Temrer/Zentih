package com.Temrer.MyTrello.View.Console;

public abstract class Command {
    private final String key;
    private final String description;
    
    public Command(String key, String desc) {
        this.key = key;
        this.description = desc;
    }
    
    public abstract void execute();
    
    public String getKey() {
        return key;
    }
    
    public String getDescription() {
        return description;
    }
}
