package com.arinterior.core;

import com.arinterior.model.ARTransformState;
import com.arinterior.model.FurnitureItem;
import com.arinterior.model.RoomCategory;
import java.util.List;
import java.util.Locale;

/**
 * Lightweight zero-dependency JSON serializer for MVC REST API responses.
 */
public final class JsonSerializer {
    private JsonSerializer() {}

    public static String escape(String text) {
        if (text == null) return "";
        StringBuilder sb = new StringBuilder(text.length() + 16);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String toJson(RoomCategory cat) {
        return String.format(
                "{\"id\":\"%s\",\"name\":\"%s\",\"tagline\":\"%s\",\"iconName\":\"%s\",\"accentColor\":\"%s\"}",
                escape(cat.getId()),
                escape(cat.getName()),
                escape(cat.getTagline()),
                escape(cat.getIconName()),
                escape(cat.getAccentColor()));
    }

    public static String toJsonCategories(List<RoomCategory> categories) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < categories.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(toJson(categories.get(i)));
        }
        return sb.append(']').toString();
    }

    public static String toJson(FurnitureItem item) {
        return String.format(
                "{\"id\":\"%s\",\"categoryId\":\"%s\",\"name\":\"%s\",\"style\":\"%s\","
                        + "\"dimensions\":\"%s\",\"material\":\"%s\",\"priceDisplay\":\"%s\","
                        + "\"imagePath\":\"%s\",\"modelType\":\"%s\",\"primaryColor\":\"%s\","
                        + "\"secondaryColor\":\"%s\",\"description\":\"%s\"}",
                escape(item.getId()),
                escape(item.getCategoryId()),
                escape(item.getName()),
                escape(item.getStyle()),
                escape(item.getDimensions()),
                escape(item.getMaterial()),
                escape(item.getPriceDisplay()),
                escape(item.getImagePath()),
                escape(item.getModelType()),
                escape(item.getPrimaryColor()),
                escape(item.getSecondaryColor()),
                escape(item.getDescription()));
    }

    public static String toJsonItems(List<FurnitureItem> items) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(toJson(items.get(i)));
        }
        return sb.append(']').toString();
    }

    public static String toJson(ARTransformState state) {
        return String.format(
                Locale.US,
                "{\"itemId\":\"%s\",\"scale\":%.2f,\"rotationY\":%.1f,\"rotationX\":%.1f,\"offsetX\":%.3f,\"offsetY\":%.3f}",
                escape(state.getItemId()),
                state.getScale(),
                state.getRotationY(),
                state.getRotationX(),
                state.getOffsetX(),
                state.getOffsetY());
    }
}
