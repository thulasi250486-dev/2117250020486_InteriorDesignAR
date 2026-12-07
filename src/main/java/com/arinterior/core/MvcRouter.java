package com.arinterior.core;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * MVC Front Controller router mapping HTTP method + path to controller handlers and static resources.
 */
public class MvcRouter implements HttpHandler {

    @FunctionalInterface
    public interface RouteHandler {
        void handle(HttpRequestContext ctx) throws IOException;
    }

    private final Map<String, RouteHandler> routes = new LinkedHashMap<>();
    private final Path staticRoot;

    public MvcRouter(Path staticRoot) {
        this.staticRoot = staticRoot;
    }

    public void get(String path, RouteHandler handler) {
        routes.put("GET:" + path, handler);
    }

    public void post(String path, RouteHandler handler) {
        routes.put("POST:" + path, handler);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            HttpRequestContext ctx = new HttpRequestContext(exchange);
            String path = ctx.getPath();

            if (path.startsWith("/static/")) {
                serveStatic(exchange, path.substring("/static/".length()));
                return;
            }

            String key = ctx.getMethod() + ":" + path;
            RouteHandler handler = routes.get(key);
            if (handler != null) {
                handler.handle(ctx);
                return;
            }

            HttpResponseWriter.sendHtml(
                    exchange,
                    404,
                    "<html><body style='font-family:sans-serif;padding:40px'><h2>404 - Page Not Found</h2><p>Route not mapped in MVC Router: "
                            + path
                            + "</p><a href='/'>Return Home</a></body></html>");
        } catch (Exception e) {
            e.printStackTrace();
            HttpResponseWriter.sendJson(
                    exchange,
                    500,
                    "{\"error\":\"Internal Server Error\",\"message\":\"" + JsonSerializer.escape(e.getMessage()) + "\"}");
        }
    }

    private void serveStatic(HttpExchange exchange, String relativePath) throws IOException {
        String cleanRel = relativePath.replace("\\", "/");
        if (cleanRel.contains("..")) {
            HttpResponseWriter.sendJson(exchange, 403, "{\"error\":\"Forbidden\"}");
            return;
        }

        if (staticRoot != null) {
            Path target = staticRoot.resolve(cleanRel).normalize();
            if (target.startsWith(staticRoot) && Files.isRegularFile(target)) {
                byte[] bytes = Files.readAllBytes(target);
                HttpResponseWriter.sendBytes(exchange, 200, HttpResponseWriter.detectContentType(cleanRel), bytes);
                return;
            }
        }

        String resourcePath = "/static/" + cleanRel;
        try (InputStream is = MvcRouter.class.getResourceAsStream(resourcePath)) {
            if (is != null) {
                byte[] bytes = is.readAllBytes();
                HttpResponseWriter.sendBytes(exchange, 200, HttpResponseWriter.detectContentType(cleanRel), bytes);
                return;
            }
        }

        HttpResponseWriter.sendJson(exchange, 404, "{\"error\":\"Static asset not found\"}");
    }
}
