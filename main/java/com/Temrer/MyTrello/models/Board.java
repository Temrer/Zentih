package com.Temrer.MyTrello.models;

public record Board(String name, Integer id) implements IBoard{
    public String getName() {return name;}
    public Integer getID() {return id;}
}
