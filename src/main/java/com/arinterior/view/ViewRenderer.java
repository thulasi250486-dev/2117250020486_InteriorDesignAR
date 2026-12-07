package com.arinterior.view;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * MVC View layer responsible for loading HTML templates and binding model variables into rendered views.
 */
public class ViewRenderer {
    private final Path templateRoot;

    public ViewRenderer(Path templateRoot) {
        this.templateRoot = templateRoot;
    }

    public String render(String templateName, Map<String, String> model) throws IOException {
        String content = loadTemplate(templateName);
        for (Map.Entry<String, String> entry : model.entrySet()) {
            String placeholder = "{{" + entry.getKey() + "}}";
            content = content.replace(placeholder, entry.getValue() == null ? "" : entry.getValue());
        }
        return content;
    }

    public String renderWithLayout(String pageTitle, String activeNav, String contentTemplate, Map<String, String> model)
            throws IOException {
        String innerHtml = render(contentTemplate, model);
        String layout = loadTemplate("layout.html");
        layout = layout.replace("{{pageTitle}}", escapeHtml(pageTitle));
        layout = layout.replace("{{navHomeActive}}", "home".equals(activeNav) ? "active" : "");
        layout = layout.replace("{{navCatalogActive}}", "catalog".equals(activeNav) ? "active" : "");
        layout = layout.replace("{{navArActive}}", "ar".equals(activeNav) ? "active" : "");
        layout = layout.replace("{{navArchActive}}", "architecture".equals(activeNav) ? "active" : "");
        layout = layout.replace("{{content}}", innerHtml);
        return layout;
    }

    private String loadTemplate(String name) throws IOException {
        if (templateRoot != null) {
            Path file = templateRoot.resolve(name);
            if (Files.isRegularFile(file)) {
                return Files.readString(file, StandardCharsets.UTF_8);
            }
        }
        try (InputStream is = ViewRenderer.class.getResourceAsStream("/templates/" + name)) {
            if (is != null) {
                return new String(is.readAllBytes(), StandardCharsets.UTF_8);
            }
        }
        throw new IOException("Template not found: " + name);
    }

    public static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
