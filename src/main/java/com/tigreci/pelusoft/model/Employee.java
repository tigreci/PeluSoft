package com.tigreci.pelusoft.model;

import java.util.Objects;

public class Employee {
    private Long id;
    private Long salonId;
    private String name;
    private String role;
    private boolean active = true;

    public Employee() {}

    public Employee(Long id, Long salonId, String name, String role, boolean active) {
        this.id = id; this.salonId = salonId; this.name = name; this.role = role; this.active = active;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSalonId() { return salonId; }
    public void setSalonId(Long salonId) { this.salonId = salonId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public boolean equals(Object o) { if (this == o) return true; if (o == null || getClass() != o.getClass()) return false; Employee emp = (Employee) o; return Objects.equals(id, emp.id); }
    @Override
    public int hashCode() { return Objects.hash(id); }
}

