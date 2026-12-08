package com.arinterior.controller;

import com.arinterior.core.HttpRequestContext;
import com.arinterior.core.HttpResponseWriter;
import com.arinterior.model.FurnitureItem;
import com.arinterior.model.RoomCategory;
import com.arinterior.service.InteriorDesignService;
import com.arinterior.view.ViewRenderer;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MVC Controller for browsing interior categories (Kitchen, Dining, Living, etc.) and selecting items for AR.
 */
public class CatalogController {
    private final InteriorDesignService designService;
    private final ViewRenderer viewRenderer;

    public CatalogController(InteriorDesignService designService, ViewRenderer viewRenderer) {
        this.designService = designService;
        this.viewRenderer = viewRenderer;
    }

    public void showCatalog(HttpRequestContext ctx) throws IOException {
        String categoryId = ctx.getQueryParam("category", "all");
        String query = ctx.getQueryParam("q", "");
        HttpResponseWriter.sendHtml(ctx.getExchange(), 200, renderCatalogHtml(categoryId, query));
    }

    public String renderCatalogHtml(String categoryId, String query) throws IOException {
        List<RoomCategory> categories = designService.getCategories();
        List<FurnitureItem> items = designService.getItems(categoryId, query);

        String categoryHeading = "All Interior Collections";
        String categorySubheading = "Choose a room category and select any furniture image to launch it in 3D AR Camera.";
        if (!"all".equalsIgnoreCase(categoryId)) {
            var matched = designService.getCategory(categoryId);
            if (matched.isPresent()) {
                categoryHeading = matched.get().getName() + " Collection";
                categorySubheading = matched.get().getTagline() + " — Select any piece below to open in your AR camera.";
            }
        }

        Map<String, String> model = new HashMap<>();
        model.put("categoryHeading", ViewRenderer.escapeHtml(categoryHeading));
        model.put("categorySubheading", ViewRenderer.escapeHtml(categorySubheading));
        model.put("selectedCategory", ViewRenderer.escapeHtml(categoryId));
        model.put("searchQuery", ViewRenderer.escapeHtml(query));
        model.put("categoryTabsHtml", buildCategoryTabsHtml(categories, categoryId));
        model.put("itemsGridHtml", buildItemsGridHtml(items, categories));
        model.put("totalItemsCount", String.valueOf(items.size()));

        return viewRenderer.renderWithLayout(
                categoryHeading + " — SpatiaAR", "catalog", "catalog.html", model);
    }

    public static String buildCategoryTabsHtml(List<RoomCategory> categories, String selectedCategory) {
        StringBuilder sb = new StringBuilder();
        boolean allActive = selectedCategory == null || selectedCategory.isBlank() || "all".equalsIgnoreCase(selectedCategory);
        sb.append("<button type=\"button\" class=\"cat-pill ")
                .append(allActive ? "active" : "")
                .append("\" data-category=\"all\">All Rooms</button>");

        for (RoomCategory cat : categories) {
            boolean active = cat.getId().equalsIgnoreCase(selectedCategory);
            sb.append("<button type=\"button\" class=\"cat-pill ")
                    .append(active ? "active" : "")
                    .append("\" data-category=\"")
                    .append(ViewRenderer.escapeHtml(cat.getId()))
                    .append("\">")
                    .append(ViewRenderer.escapeHtml(cat.getName()))
                    .append("</button>");
        }
        return sb.toString();
    }

    public static String buildItemsGridHtml(List<FurnitureItem> items, List<RoomCategory> categories) {
        if (items.isEmpty()) {
            return "<div class='empty-state'><h3>No matching interior items found</h3>"
                    + "<p>Try clearing your search or selecting another room category like Kitchen or Dining.</p></div>";
        }

        Map<String, String> catNames = new HashMap<>();
        for (RoomCategory c : categories) {
            catNames.put(c.getId(), c.getName());
        }

        StringBuilder sb = new StringBuilder();
        for (FurnitureItem item : items) {
            String catName = catNames.getOrDefault(item.getCategoryId(), item.getCategoryId());
            sb.append("<article class=\"item-card\" data-category=\"")
                    .append(ViewRenderer.escapeHtml(item.getCategoryId()))
                    .append("\" data-name=\"")
                    .append(ViewRenderer.escapeHtml(item.getName().toLowerCase()))
                    .append("\" data-material=\"")
                    .append(ViewRenderer.escapeHtml(item.getMaterial().toLowerCase()))
                    .append("\">")
                    .append("<a class=\"item-thumb-link\" href=\"/ar?itemId=")
                    .append(ViewRenderer.escapeHtml(item.getId()))
                    .append("\" title=\"Open ")
                    .append(ViewRenderer.escapeHtml(item.getName()))
                    .append(" in 3D AR Camera\">")
                    .append("<div class=\"item-thumb\">")
                    .append("<span class=\"item-cat-badge\">").append(ViewRenderer.escapeHtml(catName)).append("</span>")
                    .append("<span class=\"item-3d-badge\">3D AR Ready</span>")
                    .append("<img src=\"").append(ViewRenderer.escapeHtml(item.getImagePath())).append("\" alt=\"")
                    .append(ViewRenderer.escapeHtml(item.getName())).append("\" loading=\"lazy\"/>")
                    .append("</div></a>")
                    .append("<div class=\"item-body\">")
                    .append("<div class=\"item-meta-row\">")
                    .append("<span class=\"item-style\">").append(ViewRenderer.escapeHtml(item.getStyle())).append("</span>")
                    .append("<span class=\"item-price\">").append(ViewRenderer.escapeHtml(item.getPriceDisplay())).append("</span>")
                    .append("</div>")
                    .append("<h3 class=\"item-title\">").append(ViewRenderer.escapeHtml(item.getName())).append("</h3>")
                    .append("<p class=\"item-desc\">").append(ViewRenderer.escapeHtml(item.getDescription())).append("</p>")
                    .append("<div class=\"item-specs\">")
                    .append("<span><strong>Size:</strong> ").append(ViewRenderer.escapeHtml(item.getDimensions())).append("</span>")
                    .append("<span><strong>Material:</strong> ").append(ViewRenderer.escapeHtml(item.getMaterial())).append("</span>")
                    .append("</div>")
                    .append("<div class=\"item-actions\">")
                    .append("<a class=\"btn btn-primary btn-full\" href=\"/ar?itemId=")
                    .append(ViewRenderer.escapeHtml(item.getId()))
                    .append("\">")
                    .append("<svg viewBox='0 0 24 24' width='18' height='18' fill='none' stroke='currentColor' stroke-width='2'><path d='M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z'/><circle cx='12' cy='13' r='4'/></svg>")
                    .append("Choose & Open AR Camera</a>")
                    .append("</div>")
                    .append("</div></article>");
        }
        return sb.toString();
    }
}
