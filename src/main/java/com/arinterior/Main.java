package com.arinterior;

import com.arinterior.controller.ARStudioController;
import com.arinterior.controller.ApiController;
import com.arinterior.controller.CatalogController;
import com.arinterior.controller.HomeController;
import com.arinterior.core.MvcRouter;
import com.arinterior.repository.InteriorCatalogRepository;
import com.arinterior.service.InteriorDesignService;
import com.arinterior.view.ViewRenderer;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.Executors;

/**
 * Application entry point for SpatiaAR: AR-Based Interior Design System using Java & MVC Architecture.
 */
public class Main {
    public static void main(String[] args) throws IOException {
        int port = resolvePort(args);

        Path resourcesRoot = resolveResourcesRoot();
        Path templatesRoot = resourcesRoot != null ? resourcesRoot.resolve("templates") : null;
        Path staticRoot = resourcesRoot != null ? resourcesRoot.resolve("static") : null;

        // 1. Model / Repository & Service Layer
        InteriorCatalogRepository repository = new InteriorCatalogRepository();
        InteriorDesignService designService = new InteriorDesignService(repository);

        // 2. View Layer
        ViewRenderer viewRenderer = new ViewRenderer(templatesRoot);

        // 3. Controller Layer
        HomeController homeController = new HomeController(designService, viewRenderer);
        CatalogController catalogController = new CatalogController(designService, viewRenderer);
        ARStudioController arStudioController = new ARStudioController(designService, viewRenderer);
        ApiController apiController = new ApiController(designService);

        // 4. Front Controller / MVC Router
        MvcRouter router = new MvcRouter(staticRoot);
        router.get("/", homeController::showHome);
        router.get("/catalog", catalogController::showCatalog);
        router.get("/ar", arStudioController::showArStudio);
        router.get("/architecture", homeController::showArchitecture);

        router.get("/api/categories", apiController::getCategories);
        router.get("/api/items", apiController::getItems);
        router.get("/api/ar-state", apiController::getArState);
        router.post("/api/ar-state", apiController::saveArState);

        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/", router);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();

        System.out.println("============================================================");
        System.out.println("  SpatiaAR - AR Based Interior Design System (Java MVC)");
        System.out.println("  Server running at: http://localhost:" + port);
        System.out.println("  Catalog URL:       http://localhost:" + port + "/catalog");
        System.out.println("  AR Studio URL:     http://localhost:" + port + "/ar?itemId=kitchen-island");
        System.out.println("============================================================");
    }

    private static int resolvePort(String[] args) {
        for (String arg : args) {
            if (arg.startsWith("--port=")) {
                try {
                    return Integer.parseInt(arg.substring("--port=".length()));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.isBlank()) {
            try {
                return Integer.parseInt(envPort);
            } catch (NumberFormatException ignored) {
            }
        }
        return 8080;
    }

    private static Path resolveResourcesRoot() {
        Path direct = Paths.get("src", "main", "resources");
        if (Files.isDirectory(direct)) {
            return direct.toAbsolutePath().normalize();
        }
        return null;
    }
}
