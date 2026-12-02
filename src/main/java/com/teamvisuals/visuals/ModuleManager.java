package com.teamvisuals.visuals.gui;

public class Module {
    private String name;
    private Category category;
    private boolean toggled;

    public Module(String name, Category category) {
        this.name = name;
        this.category = category;
        this.toggled = false;
    }

    public String getName() { return name; }
    public Category getCategory() { return category; }
    public boolean isToggled() { return toggled; }
    public void toggle() { this.toggled = !this.toggled; }
}
