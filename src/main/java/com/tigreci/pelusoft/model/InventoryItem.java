package com.tigreci.pelusoft.model;

import java.util.Objects;

public class InventoryItem {
    private Long id;
    private Long salonId;
    private String sku;
    private String name;
    private int quantity;
    private int reorderLevel;
    private double cost;

    public InventoryItem() {}

    public InventoryItem(Long id, Long salonId, String sku, String name, int quantity, int reorderLevel, double cost) {
        this.id = id; this.salonId = salonId; this.sku = sku; this.name = name; this.quantity = quantity; this.reorderLevel = reorderLevel; this.cost = cost;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSalonId() { return salonId; }
    public void setSalonId(Long salonId) { this.salonId = salonId; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }
    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }

    @Override
    public boolean equals(Object o) { if (this == o) return true; if (o == null || getClass() != o.getClass()) return false; InventoryItem i = (InventoryItem) o; return Objects.equals(id, i.id); }
    @Override
    public int hashCode() { return Objects.hash(id); }
}

