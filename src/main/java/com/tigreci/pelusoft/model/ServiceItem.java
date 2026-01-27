package com.tigreci.pelusoft.model;

import java.util.Objects;

public class ServiceItem {
    private Long id;
    private Long salonId;
    private String name;
    private double price;
    private int durationMinutes;

    public ServiceItem() {}

    public ServiceItem(Long id, Long salonId, String name, double price, int durationMinutes) {
        this.id = id; this.salonId = salonId; this.name = name; this.price = price; this.durationMinutes = durationMinutes;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSalonId() { return salonId; }
    public void setSalonId(Long salonId) { this.salonId = salonId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    @Override
    public boolean equals(Object o) { if (this == o) return true; if (o == null || getClass() != o.getClass()) return false; ServiceItem s = (ServiceItem) o; return Objects.equals(id, s.id); }
    @Override
    public int hashCode() { return Objects.hash(id); }
}

