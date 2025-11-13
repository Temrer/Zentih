package com.Temrer.MyTrello.Themes;

public class Theme {
    public final String name;
    public final String primaryColor;
    public final String backgroundColor;
    public final String lightTextColor;
    public final String darkTextColor;
    public final String secondaryColor;
    public String radius = "10px";


    // Some built-in examples
    public static Theme LIGHT = new Theme("Light", "#17a6ff","#e6e6e6","#ffffff", "#000000", "#ffffff");
    public static Theme DARK  = new Theme("Dark",  "#1e88e5","#2b2b2b", "#2b2b2b", "#ffffff", "#000000");

    public Theme(String name,
                 String primaryColor,
                 String secondaryColor,
                 String backgroundColor,
                 String lightTextColor,
                 String darkTextColor) {
        this.name = name;
        this.secondaryColor = secondaryColor;
        this.primaryColor = primaryColor;
        this.backgroundColor = backgroundColor;
        this.lightTextColor = lightTextColor;
        this.darkTextColor = darkTextColor;
    }

    public Theme(String name,
                 String primaryColor,
                 String secondaryColor,
                 String backgroundColor,
                 String lightTextColor,
                 String darkTextColor,
                 String radius) {
        this.name = name;
        this.secondaryColor = secondaryColor;
        this.primaryColor = primaryColor;
        this.backgroundColor = backgroundColor;
        this.lightTextColor = lightTextColor;
        this.darkTextColor = darkTextColor;
        this.radius = radius;
    }

}


