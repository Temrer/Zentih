package com.Temrer.MyTrello.View.GUI.Utils;

public class AxisState {
    public double min;
    public double pref;
    public double max;

    public AxisState(double min, double pref, double max) {
        this.min = min == -1? 0 : min ;
        this.max = max  == -1? Double.MAX_VALUE : max ;
        this.pref = pref  == -1? this.max : pref ;
    }

    @Override
    public String toString() {
        return "AxisState{" +
                "min=" + min +
                ", pref=" + pref +
                ", max=" + max +
                '}';
    }
}
