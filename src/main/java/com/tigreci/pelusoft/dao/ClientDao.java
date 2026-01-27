package com.tigreci.pelusoft.dao;

import com.tigreci.pelusoft.model.Client;

import java.util.List;
import java.util.Optional;

public interface ClientDao extends GenericDao<Client, Long> {
    List<Client> findBySalonCode(String salonCode);
    List<Client> searchByName(String salonCode, String q);
}

