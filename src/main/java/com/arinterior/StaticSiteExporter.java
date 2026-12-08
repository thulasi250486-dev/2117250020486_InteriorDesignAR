package com.arinterior;

import com.arinterior.controller.ARStudioController;
import com.arinterior.controller.CatalogController;
import com.arinterior.controller.HomeController;
import com.arinterior.core.JsonSerializer;
import com.arinterior.repository.InteriorCatalogRepository;
import com.arinterior.service.InteriorDesignService;
import com.arinterior.view.ViewRenderer;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;

/**
 * Exports the Java MVC rendered views, JSON catalog, and static assets into docs/ for GitHub Pages (github.io).
 */
public class StaticSiteExporter {
    public static void main(String[] args) throws IOException {
        Path resourcesRoot = Paths.get("src", "main", "resources").toAbsolutePath().normalize();
        Path templatesRoot = resourcesRoot.resolve("templates");
        Path staticRoot = resourcesRoot.resolve("static");
        Path docsRoot = Paths.get("docs").toAbsolutePath().normalize();

        InteriorCatalogRepository repository = new InteriorCatalogRepository();
        InteriorDesignService designService = new InteriorDesignService(repository);
        ViewRenderer viewRenderer = new ViewRenderer(templatesRoot);

        HomeController homeController = new HomeController(designService, viewRenderer);
        CatalogController catalogController = new CatalogController(designService, viewRenderer);
        ARStudioController arStudioController = new ARStudioController(designService, viewRenderer);

        Files.createDirectories(docsRoot);
        Files.createDirectories(docsRoot.resolve("api"));

        writeHtml(docsRoot.resolve("index.html"), rewriteForStatic(homeController.renderHomeHtml("all", "")));
        writeHtml(docsRoot.resolve("catalog.html"), rewriteForStatic(catalogController.renderCatalogHtml("all", "")));
        writeHtml(docsRoot.resolve("ar.html"), rewriteForStatic(arStudioController.renderArStudioHtml("kitchen-island")));
        writeHtml(docsRoot.resolve("architecture.html"), rewriteForStatic(homeController.renderArchitectureHtml()));

        Files.writeString(
                docsRoot.resolve("api").resolve("categories.json"),
                JsonSerializer.toJsonCategories(designService.getCategories()),
                StandardCharsets.UTF_8);
        Files.writeString(
                docsRoot.resolve("api").resolve("items.json"),
                JsonSerializer.toJsonItems(designService.getItems("all", "")),
                StandardCharsets.UTF_8);

        copyDirectory(staticRoot, docsRoot.resolve("static"));
        System.out.println("Exported static GitHub Pages bundle to: " + docsRoot);
    }

    private static void writeHtml(Path target, String html) throws IOException {
        Files.writeString(target, html, StandardCharsets.UTF_8);
    }

    private static String rewriteForStatic(String html) {
        return html
                .replace("href=\"/\"", "href=\"./index.html\"")
                .replace("href=\"/catalog\"", "href=\"./catalog.html\"")
                .replace("href=\"/catalog?", "href=\"./catalog.html?")
                .replace("href=\"/ar?", "href=\"./ar.html?")
                .replace("href=\"/architecture\"", "href=\"./architecture.html\"")
                .replace("href=\"/static/", "href=\"./static/")
                .replace("src=\"/static/", "src=\"./static/")
                .replace("href=\"/api/categories\"", "href=\"./api/categories.json\"")
                .replace("href=\"/api/items\"", "href=\"./api/items.json\"")
                .replace("href=\"/api/items?category=kitchen\"", "href=\"./api/items.json\"")
                .replace("href=\"/api/ar-state?itemId=kitchen-island\"", "href=\"./ar.html?itemId=kitchen-island\"");
    }

    private static void copyDirectory(Path source, Path target) throws IOException {
        try (Stream<Path> walk = Files.walk(source)) {
            for (Path src : walk.toList()) {
                Path rel = source.relativize(src);
                Path dest = target.resolve(rel);
                if (Files.isDirectory(src)) {
                    Files.createDirectories(dest);
                } else {
                    Files.copy(src, dest, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }
}
