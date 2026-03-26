package com.cts.javasimsfx;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class InventoryItem {

    private int itemId;
    private final SimpleStringProperty itemName;
    private final SimpleStringProperty category;
    private final SimpleIntegerProperty quantity;
    private final SimpleStringProperty location;
    private final SimpleStringProperty condition;
    private final SimpleStringProperty supplier;

    public InventoryItem(String itemName, String category, int quantity,
                         String location, String condition, String supplier) {
        this(0, itemName, category, quantity, location, condition, supplier);
    }

    public InventoryItem(int itemId, String itemName, String category, int quantity,
                         String location, String condition, String supplier) {
        this.itemId    = itemId;
        this.itemName  = new SimpleStringProperty(itemName);
        this.category  = new SimpleStringProperty(category);
        this.quantity  = new SimpleIntegerProperty(quantity);
        this.location  = new SimpleStringProperty(location);
        this.condition = new SimpleStringProperty(condition);
        this.supplier  = new SimpleStringProperty(supplier);
    }

    public int getItemId()          { return itemId; }
    public void setItemId(int id)   { this.itemId = id; }

    public String getItemName()  { return itemName.get(); }
    public void setItemName(String v)  { itemName.set(v); }
    public StringProperty itemNameProperty()  { return itemName; }

    public String getCategory()  { return category.get(); }
    public void setCategory(String v)  { category.set(v); }
    public StringProperty categoryProperty()  { return category; }

    public int getQuantity()  { return quantity.get(); }
    public void setQuantity(int v)  { quantity.set(v); }
    public IntegerProperty quantityProperty()  { return quantity; }

    public String getLocation()  { return location.get(); }
    public void setLocation(String v)  { location.set(v); }
    public StringProperty locationProperty()  { return location; }

    public String getCondition()  { return condition.get(); }
    public void setCondition(String v)  { condition.set(v); }
    public StringProperty conditionProperty()  { return condition; }

    public String getSupplier()  { return supplier.get(); }
    public void setSupplier(String v)  { supplier.set(v); }
    public StringProperty supplierProperty()  { return supplier; }
}
