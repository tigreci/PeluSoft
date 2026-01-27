package com.tigreci.pelusoft.dao;

import com.tigreci.pelusoft.model.Appointment;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentDao extends GenericDao<Appointment, Long> {
    List<Appointment> findBySalonCodeAndRange(String salonCode, LocalDateTime from, LocalDateTime to);
}

