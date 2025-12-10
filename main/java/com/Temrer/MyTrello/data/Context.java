package com.Temrer.MyTrello.data;

public record Context(int pos, int parentId) {
    @Override
    public String toString() {
        return "("+pos + " " + parentId+")";
    }
}
