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
 * MVC Controller for the Home landing page and MVC Architecture overview page.
 */
public class HomeController {
    private final InteriorDesignService designService;
    private final ViewRenderer viewRenderer;

    public HomeController(InteriorDesignService designService, ViewRenderer viewRenderer) {
        this.designService = designService;
        this.viewRenderer = viewRenderer;
    }

    public void showHome(HttpRequestContext ctx) throws IOException {
        String selectedCategory = ctx.getQueryParam("category", "all");
        String query = ctx.getQueryParam("q", "");
        HttpResponseWriter.sendHtml(ctx.getExchange(), 200, renderHomeHtml(selectedCategory, query));
    }

    public String renderHomeHtml(String selectedCategory, String query) throws IOException {
        List<RoomCategory> categories = designService.getCategories();
        List<FurnitureItem> items = designService.getItems(selectedCategory, query);

        Map<String, String> model = new HashMap<>();
        model.put("categoryCardsHtml", buildCategoryCardsHtml(categories, selectedCategory));
        model.put("categoryTabsHtml", CatalogController.buildCategoryTabsHtml(categories, selectedCategory));
        model.put("itemsGridHtml", CatalogController.buildItemsGridHtml(items, categories));
        model.put("selectedCategoryName", resolveCategoryLabel(categories, selectedCategory));
        model.put("searchQuery", ViewRenderer.escapeHtml(query));
        model.put("totalItemsCount", String.valueOf(items.size()));

        return viewRenderer.renderWithLayout(
                "SpatiaAR — AR Interior Design System (Java MVC)", "home", "home.html", model);
    }

    public void showArchitecture(HttpRequestContext ctx) throws IOException {
        HttpResponseWriter.sendHtml(ctx.getExchange(), 200, renderArchitectureHtml());
    }

    public String renderArchitectureHtml() throws IOException {
        Map<String, String> model = new HashMap<>();
        model.put("categoryCount", String.valueOf(designService.getCategories().size()));
        model.put("itemCount", String.valueOf(designService.getItems("all", "").size()));

        return viewRenderer.renderWithLayout(
                "Java MVC Architecture — SpatiaAR", "architecture", "architecture.html", model);
    }

    private String resolveCategoryLabel(List<RoomCategory> categories, String selectedCategory) {
        if ("all".equalsIgnoreCase(selectedCategory)) {
            return "All Interior Spaces";
        }
        return categories.stream()
                .filter(c -> c.getId().equalsIgnoreCase(selectedCategory))
                .map(RoomCategory::getName)
                .findFirst()
                .orElse("All Interior Spaces");
    }

    private String buildCategoryCardsHtml(List<RoomCategory> categories, String selectedCategory) {
        StringBuilder sb = new StringBuilder();
        for (RoomCategory cat : categories) {
            boolean active = cat.getId().equalsIgnoreCase(selectedCategory);
            long count = designService.countItemsInCategory(cat.getId());
            sb.append("<a href=\"/catalog?category=")
                    .append(ViewRenderer.escapeHtml(cat.getId()))
                    .append("\" class=\"room-card ")
                    .append(active ? "is-active" : "")
                    .append("\" style=\"--room-accent:")
                    .append(ViewRenderer.escapeHtml(cat.getAccentColor()))
                    .append("\">")
                    .append("<div class=\"room-card-badge\">")
                    .append(getCategorySvgIcon(cat.getIconName()))
                    .append("</div>")
                    .append("<div class=\"room-card-body\">")
                    .append("<h3>").append(ViewRenderer.escapeHtml(cat.getName())).append("</h3>")
                    .append("<p>").append(ViewRenderer.escapeHtml(cat.getTagline())).append("</p>")
                    .append("</div>")
                    .append("<span class=\"room-card-count\">").append(count).append(" models</span>")
                    .append("</a>");
        }
        return sb.toString();
    }

    public static String getCategorySvgIcon(String iconName) {
        return switch (iconName) {
            case "kitchen" ->
                    "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='1.8'><path d='M3 10h18v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-9Z'/><path d='M7 10V5a2 2 0 0 1 2-2h6a2 2 0 0 1 2 2v5'/><line x1='8' y1='14' x2='10' y2='14'/><line x1='14' y1='14' x2='16' y2='14'/></svg>";
            case "dining" ->
                    "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='1.8'><path d='M4 11h16'/><path d='M6 11v8'/><path d='M18 11v8'/><path d='M9 11c0-3 1.5-5 3-5s3 2 3 5'/><path d='M2 15h3v4'/><path d='M22 15h-3v4'/></svg>";
            case "living" ->
                    "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='1.8'><path d='M4 11V7a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v4'/><path d='M2 11h20v6a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2v-6Z'/><path d='M6 19v2'/><path d='M18 19v2'/></svg>";
            case "bedroom" ->
                    "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='1.8'><path d='M3 7v11'/><path d='M21 11v7'/><path d='M3 14h18'/><path d='M5 10h5v4H5z'/><path d='M12 10h7a2 2 0 0 1 2 2v2h-9v-4Z'/></svg>";
            case "office" ->
                    "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='1.8'><rect x='4' y='4' width='16' height='10' rx='1.5'/><path d='M9 14v4'/><path d='M15 14v4'/><path d='M6 18h12'/></svg>";
            default ->
                    "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='1.8'><path d='M4 12h16v3a5 5 0 0 1-5 5H9a5 5 0 0 1-5-5v-3Z'/><path d='M7 12V6a2 2 0 0 1 4 0v1'/></svg>";
        };
    }
}
