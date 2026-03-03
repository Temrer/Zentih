package com.Temrer.MyTrello.Service;

import com.Temrer.MyTrello.View.GUI.Components.ListCard;

public interface IUiService {
    void addList(ListCard list);

    void refresh();

    void refresh(int listId);
}
