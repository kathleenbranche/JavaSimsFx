package com.cts.javasimsfx;

public class SupplierItem {
    private final String itemName;
    private final String category;
    private final String quantity;

    public SupplierItem(String n, String c, String q) {
        itemName = n;
        category = c;
        quantity = q;
    }

    public String getItemName() { return itemName; }
    public String getCategory() { return category; }
    public String getQuantity() { return quantity; }
}
