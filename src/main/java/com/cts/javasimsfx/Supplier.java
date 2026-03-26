package com.cts.javasimsfx;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Supplier {

    private int supplierId;
    private final SimpleStringProperty name;
    private final SimpleStringProperty phone;
    private final SimpleStringProperty email;
    private final SimpleStringProperty address;

    public Supplier(String name, String phone, String email, String address) {
        this(0, name, phone, email, address);
    }

    public Supplier(int supplierId, String name, String phone, String email, String address) {
        this.supplierId = supplierId;
        this.name    = new SimpleStringProperty(name);
        this.phone   = new SimpleStringProperty(phone);
        this.email   = new SimpleStringProperty(email);
        this.address = new SimpleStringProperty(address);
    }

    public int getSupplierId()          { return supplierId; }
    public void setSupplierId(int id)   { this.supplierId = id; }

    public String getName()          { return name.get(); }
    public void   setName(String v)  { name.set(v); }
    public StringProperty nameProperty() { return name; }

    public String getPhone()          { return phone.get(); }
    public void   setPhone(String v)  { phone.set(v); }
    public StringProperty phoneProperty() { return phone; }

    public String getEmail()          { return email.get(); }
    public void   setEmail(String v)  { email.set(v); }
    public StringProperty emailProperty() { return email; }

    public String getAddress()          { return address.get(); }
    public void   setAddress(String v)  { address.set(v); }
    public StringProperty addressProperty() { return address; }
}
