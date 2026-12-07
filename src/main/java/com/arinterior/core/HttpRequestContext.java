package com.arinterior.core;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Encapsulates an incoming HTTP request for MVC controllers.
 */
public class HttpRequestContext {
    private final HttpExchange exchange;
    private final String method;
    private final String path;
    private final Map<String, String> queryParams;
    private String body;

    public HttpRequestContext(HttpExchange exchange) {
        this.exchange = exchange;
        this.method = exchange.getRequestMethod().toUpperCase();
        String rawPath = exchange.getRequestURI().getPath();
        this.path = rawPath == null || rawPath.isEmpty() ? "/" : rawPath;
        this.queryParams = parseQuery(exchange.getRequestURI().getRawQuery());
    }

    private static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> params = new HashMap<>();
        if (rawQuery == null || rawQuery.isEmpty()) {
            return params;
        }
        String[] pairs = rawQuery.split("&");
        for (String pair : pairs) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String val = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                params.put(key, val);
            } else if (!pair.isEmpty()) {
                params.put(URLDecoder.decode(pair, StandardCharsets.UTF_8), "");
            }
        }
        return params;
    }

    public HttpExchange getExchange() {
        return exchange;
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public String getQueryParam(String key) {
        return queryParams.get(key);
    }

    public String getQueryParam(String key, String defaultValue) {
        String value = queryParams.get(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    public String getBody() throws IOException {
        if (body == null) {
            try (InputStream is = exchange.getRequestBody()) {
                body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            }
        }
        return body;
    }

    public Map<String, String> parseFormOrJsonSimple() throws IOException {
        Map<String, String> result = new HashMap<>();
        String content = getBody().trim();
        if (content.isEmpty()) {
            return result;
        }
        if (content.startsWith("{") && content.endsWith("}")) {
            String inner = content.substring(1, content.length() - 1).trim();
            if (inner.isEmpty()) {
                return result;
            }
            for (String token : inner.split(",")) {
                int colon = token.indexOf(':');
                if (colon > 0) {
                    String k = stripQuotes(token.substring(0, colon).trim());
                    String v = stripQuotes(token.substring(colon + 1).trim());
                    result.put(k, v);
                }
            }
        } else {
            result.putAll(parseQuery(content));
        }
        return result;
    }

    private static String stripQuotes(String s) {
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }
}
