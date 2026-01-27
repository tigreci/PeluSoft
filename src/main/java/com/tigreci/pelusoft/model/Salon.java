package com.tigreci.pelusoft.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Salon {
    private Long id;
    private String code;
    private String name;
    private String address;
    private String phone;
    private LocalDateTime createdAt;

    public Salon() {}

    public Salon(Long id, String code, String name, String address, String phone, LocalDateTime createdAt) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Salon salon = (Salon) o;
        return Objects.equals(id, salon.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}

