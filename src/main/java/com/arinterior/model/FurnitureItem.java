package com.arinterior.model;

/**
 * Model representing a selectable interior furniture/decor item with 3D AR metadata.
 */
public class FurnitureItem {
    private final String id;
    private final String categoryId;
    private final String name;
    private final String style;
    private final String dimensions;
    private final String material;
    private final String priceDisplay;
    private final String imagePath;
    private final String modelType;
    private final String primaryColor;
    private final String secondaryColor;
    private final String description;

    public FurnitureItem(
            String id,
            String categoryId,
            String name,
            String style,
            String dimensions,
            String material,
            String priceDisplay,
            String imagePath,
            String modelType,
            String primaryColor,
            String secondaryColor,
            String description) {
        this.id = id;
        this.categoryId = categoryId;
        this.name = name;
        this.style = style;
        this.dimensions = dimensions;
        this.material = material;
        this.priceDisplay = priceDisplay;
        this.imagePath = imagePath;
        this.modelType = modelType;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public String getName() {
        return name;
    }

    public String getStyle() {
        return style;
    }

    public String getDimensions() {
        return dimensions;
    }

    public String getMaterial() {
        return material;
    }

    public String getPriceDisplay() {
        return priceDisplay;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getModelType() {
        return modelType;
    }

    public String getPrimaryColor() {
        return primaryColor;
    }

    public String getSecondaryColor() {
        return secondaryColor;
    }

    public String getDescription() {
        return description;
    }
}
