# SpatiaAR — AR-Based Interior Design System (Java & MVC Architecture)

A full-stack Java MVC web application for visualizing interior furniture and room designs in live 3D Augmented Reality.

## Key Features
- **Room Categories**: Browse **Kitchen**, **Dining**, **Living Room**, **Bedroom**, **Home Office**, and **Bathroom** collections.
- **Image-to-3D AR Camera**: Select any interior item image to immediately open the **AR Camera Studio** (`getUserMedia` live camera with automatic Virtual Room / Custom Room Photo fallback if no webcam is available).
- **Real-Time 3D WebGL Rendering & Controls**:
  - **Rotate**: `Rotate Left` / `Rotate Right` buttons, `0°–360°` slider, and direct drag-to-rotate in 3D space.
  - **Resize**: `− Size` and `+ Size` buttons (plus scroll-wheel zoom) with live scale percentage readout.
  - **Move Position & Capture**: Toggle drag mode to reposition the 3D furniture in the camera view, save transform state to the Java MVC backend, and download AR photo snapshots.

## Java MVC Project Structure
- **Model**: `com.arinterior.model` (`RoomCategory`, `FurnitureItem`, `ARTransformState`)
- **Repository & Service**: `com.arinterior.repository.InteriorCatalogRepository`, `com.arinterior.service.InteriorDesignService`
- **View**: `com.arinterior.view.ViewRenderer` + `src/main/resources/templates/*.html` + `src/main/resources/static/`
- **Controller**: `HomeController`, `CatalogController`, `ARStudioController`, `ApiController`, `core/MvcRouter`

## How to Run Locally (Windows PowerShell)
```powershell
cd C:\Users\thula\.gemini\antigravity\scratch\ar-interior-design-mvc
.\run.ps1
```
Then open `http://localhost:8080` in Chrome, Edge, or Firefox (note: `http://localhost` allows live camera access in modern browsers).

## Why GitHub Pages (`github.io`) Cannot Run Java
GitHub Pages only hosts **static files** (HTML/CSS/JS) and does **not** run a Java backend (`Main.java`, MVC Controllers, `ViewRenderer`, `/api/*`). All of your Java MVC source files are safely stored in your GitHub repository, and to run the **full live Java MVC app + HTTPS mobile AR camera** online, deploy the included `Dockerfile` on a Java/Docker host such as **Render**, **Railway**, or **Koyeb**:

1. Push the repo (including `Dockerfile` and `render.yaml`) to GitHub.
2. On [Render](https://render.com), click **New + → Web Service** (or **Blueprint**), connect `2117250020486_InteriorDesignAR`, and deploy using **Docker**.
3. Open your live `https://<app-name>.onrender.com` link on both PC and mobile — the full Java MVC backend and live AR camera will work over HTTPS.

