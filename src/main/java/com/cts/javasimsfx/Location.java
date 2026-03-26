package com.cts.javasimsfx;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Location {

    private int locationId;
    private final SimpleStringProperty name;

    public Location(String name) {
        this(0, name);
    }

    public Location(int locationId, String name) {
        this.locationId = locationId;
        this.name       = new SimpleStringProperty(name);
    }

    public int getLocationId()          { return locationId; }
    public void setLocationId(int id)   { this.locationId = id; }

    public String getName()          { return name.get(); }
    public void   setName(String v)  { name.set(v); }
    public StringProperty nameProperty() { return name; }
}
