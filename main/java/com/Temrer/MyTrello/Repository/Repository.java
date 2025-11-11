package com.Temrer.MyTrello.Repository;

import com.Temrer.MyTrello.models.IList;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

public class Repository {
    private List<IList> lists;

    public Repository() {
        lists = new ArrayList<>();
    }

    public List<IList> getList() {
        return lists;
    }

    public void addList(IList list) {
        lists.add(list);
    }

    public void removeList(IList list) {
        lists.remove(list);
    }

    public void moveList(IList list, int position) {
        lists.remove(list);
        lists.add(position, list);
    }
}
