package main.java.com.catalog.controller;

import main.java.com.catalog.entity.Medicine;
import main.java.com.catalog.service.CatalogService;

import java.util.Map;
import java.util.Objects;

public class CatalogController {
    private CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = Objects.requireNonNull(catalogService, "CatalogService tidak boleh null");
    }

    public String list(String query, Map<String, Object> model) {
        model.put("medicines", catalogService.search(query));
        model.put("query", query);
        return "catalog/list";
    }

    public String detail(Long id, Map<String, Object> model) {
        model.put("medicine", catalogService.findById(id));
        return "catalog/detail";
    }

    public String createForm(Map<String, Object> model) {
        model.put("medicine", new Medicine());
        return "catalog/form";
    }

    public String create(Medicine med) {
        catalogService.create(med);
        return "redirect:/catalog";
    }

    public String editForm(Long id, Map<String, Object> model) {
        model.put("medicine", catalogService.findById(id));
        return "catalog/form";
    }

    public String update(Long id, Medicine med) {
        catalogService.update(id, med);
        return "redirect:/catalog/" + id;
    }

    public String delete(Long id) {
        catalogService.deactivate(id);
        return "redirect:/catalog";
    }
}