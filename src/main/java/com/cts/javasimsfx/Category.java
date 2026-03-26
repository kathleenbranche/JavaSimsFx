package com.cts.javasimsfx;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Category {

    private int categoryId;
    private final SimpleStringProperty name;
    private final SimpleStringProperty description;
    private final String iconText;

    public Category(String name, String description, String iconText) {
        this(0, name, description, iconText);
    }

    public Category(int categoryId, String name, String description, String iconText) {
        this.categoryId  = categoryId;
        this.name        = new SimpleStringProperty(name);
        this.description = new SimpleStringProperty(description);
        this.iconText    = iconText;
    }

    public int getCategoryId()          { return categoryId; }
    public void setCategoryId(int id)   { this.categoryId = id; }

    public String getName()          { return name.get(); }
    public void   setName(String v)  { name.set(v); }
    public StringProperty nameProperty() { return name; }

    public String getDescription()          { return description.get(); }
    public void   setDescription(String v)  { description.set(v); }
    public StringProperty descriptionProperty() { return description; }

    public String getIconText() { return iconText; }
}
