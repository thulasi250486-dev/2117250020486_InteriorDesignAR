package com.arinterior.core;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Helper for writing HTTP responses (HTML views, JSON API payloads, and static assets).
 */
public final class HttpResponseWriter {
    private HttpResponseWriter() {}

    public static void sendHtml(HttpExchange exchange, int statusCode, String html) throws IOException {
        sendBytes(exchange, statusCode, "text/html; charset=UTF-8", html.getBytes(StandardCharsets.UTF_8));
    }

    public static void sendJson(HttpExchange exchange, int statusCode, String json) throws IOException {
        sendBytes(exchange, statusCode, "application/json; charset=UTF-8", json.getBytes(StandardCharsets.UTF_8));
    }

    public static void sendRedirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }

    public static void sendBytes(HttpExchange exchange, int statusCode, String contentType, byte[] bytes) throws IOException {
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", contentType);
        headers.set("Cache-Control", contentType.startsWith("text/html") ? "no-cache" : "public, max-age=3600");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    public static String detectContentType(String path) {
        String lower = path.toLowerCase();
        if (lower.endsWith(".css")) return "text/css; charset=UTF-8";
        if (lower.endsWith(".js")) return "application/javascript; charset=UTF-8";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".json")) return "application/json; charset=UTF-8";
        if (lower.endsWith(".html")) return "text/html; charset=UTF-8";
        return "application/octet-stream";
    }
}
