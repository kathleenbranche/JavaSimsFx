package com.cts.javasimsfx;

public class DashboardRow {
    private final String orderId;
    private final String supplier;
    private final String date;
    private final String status;
    private final String total;

    public DashboardRow(String a, String b, String c, String d, String e) {
        orderId = a;
        supplier = b;
        date = c;
        status = d;
        total = e;
    }

    public String getOrderId() { return orderId; }
    public String getSupplier() { return supplier; }
    public String getDate() { return date; }
    public String getStatus() { return status; }
    public String getTotal() { return total; }
}
