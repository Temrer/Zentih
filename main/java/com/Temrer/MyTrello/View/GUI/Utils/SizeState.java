package com.Temrer.MyTrello.View.GUI.Utils;

public class SizeState {
    AxisState Height;
    AxisState Width;
    SizeState(AxisState x, AxisState y){
        Width = x;
        Height = y;
    }

    SizeState(double minX, double prefX, double maxX, double minY, double prefY, double maxY){
        this(new AxisState(minX, prefX, maxX), new AxisState(minY, prefY, maxY));
    }
}

