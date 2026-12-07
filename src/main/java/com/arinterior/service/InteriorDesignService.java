package com.arinterior.service;

import com.arinterior.model.ARTransformState;
import com.arinterior.model.FurnitureItem;
import com.arinterior.model.RoomCategory;
import com.arinterior.repository.InteriorCatalogRepository;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service layer encapsulating business logic for room filtering, search, and AR state updates.
 */
public class InteriorDesignService {
    private final InteriorCatalogRepository repository;

    public InteriorDesignService(InteriorCatalogRepository repository) {
        this.repository = repository;
    }

    public List<RoomCategory> getCategories() {
        return repository.findAllCategories();
    }

    public Optional<RoomCategory> getCategory(String categoryId) {
        return repository.findCategoryById(categoryId);
    }

    public List<FurnitureItem> getItems(String categoryId, String searchQuery) {
        List<FurnitureItem> base = repository.findItemsByCategory(categoryId);
        if (searchQuery == null || searchQuery.isBlank()) {
            return base;
        }
        String q = searchQuery.trim().toLowerCase(Locale.ROOT);
        return base.stream()
                .filter(item -> item.getName().toLowerCase(Locale.ROOT).contains(q)
                        || item.getMaterial().toLowerCase(Locale.ROOT).contains(q)
                        || item.getStyle().toLowerCase(Locale.ROOT).contains(q)
                        || item.getDescription().toLowerCase(Locale.ROOT).contains(q))
                .collect(Collectors.toList());
    }

    public FurnitureItem getItemOrDefault(String itemId) {
        return repository.findItemById(itemId)
                .orElseGet(() -> repository.findAllItems().get(0));
    }

    public Optional<FurnitureItem> findItem(String itemId) {
        return repository.findItemById(itemId);
    }

    public ARTransformState getArState(String itemId) {
        return repository.getOrCreateArState(itemId);
    }

    public ARTransformState updateArState(
            String itemId, double scale, double rotationY, double rotationX, double offsetX, double offsetY) {
        ARTransformState updated = new ARTransformState(itemId, scale, rotationY, rotationX, offsetX, offsetY);
        return repository.saveArState(updated);
    }

    public long countItemsInCategory(String categoryId) {
        return repository.findItemsByCategory(categoryId).size();
    }
}
