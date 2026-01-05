package com.Temrer.MyTrello.models;

public record List (String Name,  Integer ID) implements IList {
    public String getName() {return Name;}
    public Integer getID() {return ID;}
}
