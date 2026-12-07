package com.arinterior.repository;

import com.arinterior.model.ARTransformState;
import com.arinterior.model.FurnitureItem;
import com.arinterior.model.RoomCategory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Data access layer (Model/Repository) holding room categories, interior items, and AR transform states.
 */
public class InteriorCatalogRepository {
    private final List<RoomCategory> categories = new ArrayList<>();
    private final Map<String, FurnitureItem> itemsById = new LinkedHashMap<>();
    private final Map<String, ARTransformState> savedArStates = new ConcurrentHashMap<>();

    public InteriorCatalogRepository() {
        seedCategories();
        seedItems();
    }

    private void seedCategories() {
        categories.add(new RoomCategory("kitchen", "Kitchen", "Islands, modular units & bar seating", "kitchen", "#B45309"));
        categories.add(new RoomCategory("dining", "Dining", "Tables, sideboards & statement lighting", "dining", "#0F766E"));
        categories.add(new RoomCategory("living", "Living Room", "Modular sofas, coffee tables & chairs", "living", "#4338CA"));
        categories.add(new RoomCategory("bedroom", "Bedroom", "Platform beds & architectural wardrobes", "bedroom", "#7E22CE"));
        categories.add(new RoomCategory("office", "Home Office", "Workstations & open shelving systems", "office", "#1D4ED8"));
        categories.add(new RoomCategory("bathroom", "Bathroom", "Floating vanities & spa fixtures", "bathroom", "#0369A1"));
    }

    private void seedItems() {
        addItem(new FurnitureItem(
                "kitchen-island",
                "kitchen",
                "Carrara Marble Kitchen Island",
                "Contemporary Culinary",
                "220 x 95 x 90 cm",
                "Carrara Marble & Matte Oak",
                "$2,490",
                "/static/images/kitchen-island.svg",
                "kitchen-island",
                "#EDEAE4",
                "#8B6242",
                "Waterfall marble kitchen island featuring fluted oak cabinetry, integrated chrome sink, and twin counter stools."));

        addItem(new FurnitureItem(
                "kitchen-cabinet",
                "kitchen",
                "Modular Culinary Wall Unit",
                "Modern Minimal",
                "240 x 60 x 210 cm",
                "Smoked Walnut & Brushed Steel",
                "$3,150",
                "/static/images/kitchen-cabinet.svg",
                "kitchen-cabinet",
                "#5C4033",
                "#D6D3D1",
                "Full-height modular kitchen cabinetry with upper glass-accented storage, quartz counter, and matte hood."));

        addItem(new FurnitureItem(
                "kitchen-barstool",
                "kitchen",
                "Nordic Counter Bar Stool",
                "Scandinavian",
                "46 x 48 x 98 cm",
                "Natural Ash & Bouclé",
                "$340",
                "/static/images/kitchen-barstool.svg",
                "kitchen-barstool",
                "#D8C8B4",
                "#6F5036",
                "Ergonomic counter-height stool with curved backrest, upholstered bouclé cushion, and brass footrest."));

        addItem(new FurnitureItem(
                "dining-table",
                "dining",
                "Tuscany Solid Oak Dining Set",
                "Warm Organic",
                "200 x 100 x 76 cm",
                "European White Oak & Linen",
                "$1,890",
                "/static/images/dining-table.svg",
                "dining-table",
                "#B98B5E",
                "#E7E0D6",
                "Six-seater solid oak dining table paired with four tailored upholstered chairs and ceramic centerpiece."));

        addItem(new FurnitureItem(
                "dining-sideboard",
                "dining",
                "Fluted Walnut Sideboard",
                "Mid-Century Modern",
                "165 x 45 x 82 cm",
                "American Walnut & Brass",
                "$1,240",
                "/static/images/dining-sideboard.svg",
                "dining-sideboard",
                "#6E472B",
                "#C59B49",
                "Low-profile dining credenza with architectural fluted cabinet doors and elevated brushed brass base."));

        addItem(new FurnitureItem(
                "dining-chandelier",
                "dining",
                "Orbital Brass Chandelier",
                "Architectural",
                "95 x 95 x 55 cm",
                "Brushed Brass & Opal Glass",
                "$680",
                "/static/images/dining-chandelier.svg",
                "dining-chandelier",
                "#C59B49",
                "#FFF9EB",
                "Balanced multi-globe dining suspension fixture casting warm ambient illumination across dining surfaces."));

        addItem(new FurnitureItem(
                "living-sofa",
                "living",
                "Atelier Modular Lounge Sofa",
                "Soft Minimalism",
                "260 x 105 x 80 cm",
                "Oatmeal Linen & Walnut",
                "$2,790",
                "/static/images/living-sofa.svg",
                "living-sofa",
                "#E3DDD3",
                "#5D422E",
                "Deep-seated three-seater modular sofa with plush tailored cushions, wide armrests, and solid wood plinth."));

        addItem(new FurnitureItem(
                "living-coffee-table",
                "living",
                "Travertine Plinth Coffee Table",
                "Sculptural",
                "110 x 110 x 36 cm",
                "Honed Roman Travertine",
                "$890",
                "/static/images/living-coffee-table.svg",
                "living-coffee-table",
                "#DFD5C5",
                "#A69884",
                "Circular architectural coffee table resting on twin intersecting stone cylinders for living spaces."));

        addItem(new FurnitureItem(
                "living-armchair",
                "living",
                "Sculpted Bouclé Accent Chair",
                "Contemporary",
                "78 x 82 x 79 cm",
                "Ivory Bouclé & Smoked Oak",
                "$760",
                "/static/images/living-armchair.svg",
                "living-armchair",
                "#F1ECE4",
                "#4B3728",
                "Curved lounge armchair with angled timber frame and wraparound textured bouclé upholstery."));

        addItem(new FurnitureItem(
                "bedroom-bed",
                "bedroom",
                "Serene Platform Queen Bed",
                "Japandi",
                "215 x 175 x 110 cm",
                "Smoked Oak & Stone Linen",
                "$2,150",
                "/static/images/bedroom-bed.svg",
                "bedroom-bed",
                "#75543B",
                "#EAE6DF",
                "Low-profile Japanese-Scandinavian platform bed with wide timber headboard, layered bedding, and twin tables."));

        addItem(new FurnitureItem(
                "bedroom-wardrobe",
                "bedroom",
                "Fluted Glass Double Wardrobe",
                "Urban Luxury",
                "180 x 60 x 215 cm",
                "Matte Charcoal & Oak",
                "$1,980",
                "/static/images/bedroom-wardrobe.svg",
                "bedroom-wardrobe",
                "#374151",
                "#C59B49",
                "Tall bedroom wardrobe featuring framed fluted panels, warm interior timber tones, and brass hardware."));

        addItem(new FurnitureItem(
                "office-desk",
                "office",
                "Minimalist Studio Work Desk",
                "Architectural",
                "160 x 75 x 75 cm",
                "Walnut Veneer & Matte Steel",
                "$1,120",
                "/static/images/office-desk.svg",
                "office-desk",
                "#7E5438",
                "#27272A",
                "Precision workspace desk with integrated cable tray, sleek side drawers, monitor riser, and task chair."));

        addItem(new FurnitureItem(
                "office-bookshelf",
                "office",
                "Architectural Grid Bookshelf",
                "Industrial Chic",
                "140 x 38 x 190 cm",
                "Blackened Steel & Oak",
                "$940",
                "/static/images/office-bookshelf.svg",
                "office-bookshelf",
                "#2D2D32",
                "#B88A5B",
                "Open-back modular shelving system with asymmetric display bays for books, plants, and studio objects."));

        addItem(new FurnitureItem(
                "bath-vanity",
                "bathroom",
                "Floating Stone Vanity & Mirror",
                "Spa Modern",
                "120 x 50 x 85 cm",
                "Fluted Oak & Ceramic",
                "$1,360",
                "/static/images/bath-vanity.svg",
                "bath-vanity",
                "#9C724D",
                "#F5F5F4",
                "Wall-mounted bathroom vanity with vessel basin, matte black mixer tap, and backlit pill mirror."));
    }

    private void addItem(FurnitureItem item) {
        itemsById.put(item.getId(), item);
    }

    public List<RoomCategory> findAllCategories() {
        return Collections.unmodifiableList(categories);
    }

    public Optional<RoomCategory> findCategoryById(String categoryId) {
        return categories.stream()
                .filter(c -> c.getId().equalsIgnoreCase(categoryId))
                .findFirst();
    }

    public List<FurnitureItem> findAllItems() {
        return new ArrayList<>(itemsById.values());
    }

    public List<FurnitureItem> findItemsByCategory(String categoryId) {
        if (categoryId == null || categoryId.isBlank() || "all".equalsIgnoreCase(categoryId)) {
            return findAllItems();
        }
        List<FurnitureItem> filtered = new ArrayList<>();
        for (FurnitureItem item : itemsById.values()) {
            if (item.getCategoryId().equalsIgnoreCase(categoryId)) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    public Optional<FurnitureItem> findItemById(String itemId) {
        if (itemId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(itemsById.get(itemId));
    }

    public ARTransformState getOrCreateArState(String itemId) {
        return savedArStates.computeIfAbsent(itemId, ARTransformState::new);
    }

    public ARTransformState saveArState(ARTransformState state) {
        savedArStates.put(state.getItemId(), state);
        return state;
    }
}
