package com.Temrer.MyTrello.models;

public record Card(String title, String description, Integer id) implements ICard{
    public String getName() {return title;}
    public String getDescription() {return description;}
    public Integer getID() {return id;}
}
