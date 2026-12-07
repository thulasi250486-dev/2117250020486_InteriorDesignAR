package com.arinterior.controller;

import com.arinterior.core.HttpRequestContext;
import com.arinterior.core.HttpResponseWriter;
import com.arinterior.core.JsonSerializer;
import com.arinterior.model.ARTransformState;
import com.arinterior.model.FurnitureItem;
import com.arinterior.service.InteriorDesignService;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * REST JSON API Controller exposing MVC model data and AR transform state persistence.
 */
public class ApiController {
    private final InteriorDesignService designService;

    public ApiController(InteriorDesignService designService) {
        this.designService = designService;
    }

    public void getCategories(HttpRequestContext ctx) throws IOException {
        String json = JsonSerializer.toJsonCategories(designService.getCategories());
        HttpResponseWriter.sendJson(ctx.getExchange(), 200, json);
    }

    public void getItems(HttpRequestContext ctx) throws IOException {
        String category = ctx.getQueryParam("category", "all");
        String q = ctx.getQueryParam("q", "");
        List<FurnitureItem> items = designService.getItems(category, q);
        HttpResponseWriter.sendJson(ctx.getExchange(), 200, JsonSerializer.toJsonItems(items));
    }

    public void getArState(HttpRequestContext ctx) throws IOException {
        String itemId = ctx.getQueryParam("itemId", "kitchen-island");
        ARTransformState state = designService.getArState(itemId);
        HttpResponseWriter.sendJson(ctx.getExchange(), 200, JsonSerializer.toJson(state));
    }

    public void saveArState(HttpRequestContext ctx) throws IOException {
        Map<String, String> payload = ctx.parseFormOrJsonSimple();
        String itemId = payload.getOrDefault("itemId", "kitchen-island");
        double scale = parseDoubleOr(payload.get("scale"), 1.0);
        double rotationY = parseDoubleOr(payload.get("rotationY"), 25.0);
        double rotationX = parseDoubleOr(payload.get("rotationX"), 18.0);
        double offsetX = parseDoubleOr(payload.get("offsetX"), 0.0);
        double offsetY = parseDoubleOr(payload.get("offsetY"), 0.0);

        ARTransformState saved = designService.updateArState(itemId, scale, rotationY, rotationX, offsetX, offsetY);
        HttpResponseWriter.sendJson(ctx.getExchange(), 200, JsonSerializer.toJson(saved));
    }

    private static double parseDoubleOr(String value, double fallback) {
        if (value == null || value.isBlank()) return fallback;
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
