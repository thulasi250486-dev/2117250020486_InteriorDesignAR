package com.arinterior.controller;

import com.arinterior.core.HttpRequestContext;
import com.arinterior.core.HttpResponseWriter;
import com.arinterior.core.JsonSerializer;
import com.arinterior.model.ARTransformState;
import com.arinterior.model.FurnitureItem;
import com.arinterior.model.RoomCategory;
import com.arinterior.service.InteriorDesignService;
import com.arinterior.view.ViewRenderer;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * MVC Controller for the live AR Camera & 3D Interior Manipulation Studio.
 */
public class ARStudioController {
    private final InteriorDesignService designService;
    private final ViewRenderer viewRenderer;

    public ARStudioController(InteriorDesignService designService, ViewRenderer viewRenderer) {
        this.designService = designService;
        this.viewRenderer = viewRenderer;
    }

    public void showArStudio(HttpRequestContext ctx) throws IOException {
        String itemId = ctx.getQueryParam("itemId", "kitchen-island");
        HttpResponseWriter.sendHtml(ctx.getExchange(), 200, renderArStudioHtml(itemId));
    }

    public String renderArStudioHtml(String itemId) throws IOException {
        FurnitureItem selectedItem = designService.getItemOrDefault(itemId);
        ARTransformState state = designService.getArState(selectedItem.getId());
        List<FurnitureItem> allItems = designService.getItems("all", "");
        List<RoomCategory> categories = designService.getCategories();

        String categoryName = categories.stream()
                .filter(c -> c.getId().equalsIgnoreCase(selectedItem.getCategoryId()))
                .map(RoomCategory::getName)
                .findFirst()
                .orElse(selectedItem.getCategoryId());

        Map<String, String> model = new HashMap<>();
        model.put("itemId", ViewRenderer.escapeHtml(selectedItem.getId()));
        model.put("itemName", ViewRenderer.escapeHtml(selectedItem.getName()));
        model.put("itemCategoryName", ViewRenderer.escapeHtml(categoryName));
        model.put("itemDimensions", ViewRenderer.escapeHtml(selectedItem.getDimensions()));
        model.put("itemMaterial", ViewRenderer.escapeHtml(selectedItem.getMaterial()));
        model.put("itemImagePath", ViewRenderer.escapeHtml(selectedItem.getImagePath()));
        model.put("itemModelType", ViewRenderer.escapeHtml(selectedItem.getModelType()));
        model.put("itemJson", JsonSerializer.toJson(selectedItem));
        model.put("initialStateJson", JsonSerializer.toJson(state));
        model.put("initialScalePercent", String.valueOf(Math.round(state.getScale() * 100)));
        model.put("initialRotationDeg", String.format(Locale.US, "%.0f", state.getRotationY()));
        model.put("quickSwitcherHtml", buildQuickSwitcherHtml(allItems, selectedItem.getId()));

        return viewRenderer.renderWithLayout(
                selectedItem.getName() + " — 3D AR Studio", "ar", "ar-studio.html", model);
    }

    private String buildQuickSwitcherHtml(List<FurnitureItem> items, String activeItemId) {
        StringBuilder sb = new StringBuilder();
        for (FurnitureItem item : items) {
            boolean active = item.getId().equals(activeItemId);
            sb.append("<a href=\"/ar?itemId=")
                    .append(ViewRenderer.escapeHtml(item.getId()))
                    .append("\" class=\"switcher-chip ")
                    .append(active ? "active" : "")
                    .append("\" title=\"")
                    .append(ViewRenderer.escapeHtml(item.getName()))
                    .append("\">")
                    .append("<img src=\"").append(ViewRenderer.escapeHtml(item.getImagePath())).append("\" alt=\"\" />")
                    .append("<span>").append(ViewRenderer.escapeHtml(item.getName())).append("</span>")
                    .append("</a>");
        }
        return sb.toString();
    }
}
