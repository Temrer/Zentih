package com.Temrer.MyTrello.View.Console;

public class TComm extends Command {
    private Runnable func;
    public TComm(String key, String desc, Runnable func) {
        super(key, desc);
        this.func = func;
    }

    @Override
    public void execute() {
        func.run();
    }
}
