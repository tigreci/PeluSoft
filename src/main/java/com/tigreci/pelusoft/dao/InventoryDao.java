package com.tigreci.pelusoft.dao;

import com.tigreci.pelusoft.model.InventoryItem;

import java.util.List;

public interface InventoryDao extends GenericDao<InventoryItem, Long> {
    List<InventoryItem> findBySalonCode(String salonCode);
    List<InventoryItem> findLowStock(String salonCode, int threshold);
}

