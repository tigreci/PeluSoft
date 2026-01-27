package com.tigreci.pelusoft.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Appointment {
    private Long id;
    private Long salonId;
    private Long clientId;
    private Long employeeId;
    private Long serviceId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;

    public Appointment() {}

    public Appointment(Long id, Long salonId, Long clientId, Long employeeId, Long serviceId, LocalDateTime startTime, LocalDateTime endTime, String status) {
        this.id = id; this.salonId = salonId; this.clientId = clientId; this.employeeId = employeeId; this.serviceId = serviceId; this.startTime = startTime; this.endTime = endTime; this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSalonId() { return salonId; }
    public void setSalonId(Long salonId) { this.salonId = salonId; }
    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public Long getServiceId() { return serviceId; }
    public void setServiceId(Long serviceId) { this.serviceId = serviceId; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public boolean equals(Object o) { if (this == o) return true; if (o == null || getClass() != o.getClass()) return false; Appointment a = (Appointment) o; return Objects.equals(id, a.id); }
    @Override
    public int hashCode() { return Objects.hash(id); }
}

