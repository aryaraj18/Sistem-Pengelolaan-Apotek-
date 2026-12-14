package com.inventory.controller;

import com.catalog.service.CatalogService;
import com.inventory.service.InventoryService;

import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;

public class InventoryController {
    private InventoryService inventoryService;
    private CatalogService catalogService;

    public InventoryController(InventoryService inventoryService, CatalogService catalogService) {
        this.inventoryService = Objects.requireNonNull(inventoryService, "InventoryService tidak boleh null");
        this.catalogService = Objects.requireNonNull(catalogService, "CatalogService tidak boleh null");
    }

    public String showStockOverlay(Map<String, Object> model) {
        model.put("medicines", catalogService.findActive());
        model.put("batches", inventoryService.cariSemuaBatch());
        return "inventory/overview";
    }

    public String showReceiveForm(Map<String, Object> model) {
        model.put("medicines", catalogService.findActive());
        return "inventory/receive";
    }

    public String receiveStock(Long id, int qty, LocalDate expiry) {
        inventoryService.terimaStok(id, qty, expiry);
        return "redirect:/inventory";
    }

    public String showBatches(Long id, Map<String, Object> model) {
        model.put("medicine", catalogService.findById(id));
        model.put("batches", inventoryService.cariBatchByObat(id));
        return "inventory/batches";
    }

    public String showHistory(Long id, Map<String, Object> model) {
        model.put("medicine", catalogService.findById(id));
        model.put("history", inventoryService.cariHistoriByObat(id));
        return "inventory/history";
    }
}