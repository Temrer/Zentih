package com.Temrer.MyTrello.Automation;

import com.Temrer.MyTrello.data.DbUtils;

public class LocalAPI {
    private final DbUtils dbUtils;

    public LocalAPI(DbUtils dbUtils) {
        this.dbUtils = dbUtils;
    }

    public void moveCard(int cardId, int listId, int targetPosition) {
    }
}
