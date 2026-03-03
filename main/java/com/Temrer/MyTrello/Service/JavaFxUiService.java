package com.Temrer.MyTrello.Service;

import com.Temrer.MyTrello.View.GUI.Components.ListCard;

import java.util.ArrayList;
import java.util.List;

public class JavaFxUiService implements IUiService{
    List<ListCard> lists = new ArrayList<>();

    public void addList(ListCard list) {
        lists.add(list);
    }

    public void refresh() {
        lists.forEach(ListCard::refresh);
    }

    public void refresh(int listId) {
        System.out.println("Refreshing list: " + listId);
        for (ListCard list : lists) {
            if (list.getCardId() == listId)
                list.refresh();
        }
    }
}
