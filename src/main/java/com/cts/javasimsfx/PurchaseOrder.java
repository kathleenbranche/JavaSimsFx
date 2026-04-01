package com.cts.javasimsfx;

public class PurchaseOrder {

    private int orderId;
    private int supplierId;
    private String supplierName;
    private int createdBy;
    private String createdByName;
    private String orderDate;
    private String status;
    private String notes;
    private int itemCount;
    private double total;

    public PurchaseOrder() {
    }

    public PurchaseOrder(int orderId, int supplierId, String supplierName,
                         int createdBy, String createdByName, String orderDate,
                         String status, String notes, int itemCount, double total) {
        this.orderId = orderId;
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.createdBy = createdBy;
        this.createdByName = createdByName;
        this.orderDate = orderDate;
        this.status = status;
        this.notes = notes;
        this.itemCount = itemCount;
        this.total = total;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    @Override
    public String toString() {
        return "PO-" + orderId;
    }
}
