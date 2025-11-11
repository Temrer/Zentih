package com.Temrer.MyTrello.models;

public interface IList {
    String getName();
    String getDescription();
    Integer getID();
    Integer getCardPosition(ICard card);
    void SetCardPosition(Integer cardID, Integer position);
    void AddCard(ICard card);
    void RemoveCard(Integer cardID);
}
