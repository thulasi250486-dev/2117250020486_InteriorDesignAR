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

## Deploying Live Without Docker (Native Java)
GitHub Pages (`github.io`) only serves static HTML/CSS/JS files and cannot run a Java backend. To host the full Java MVC application online without Docker on a Java cloud service (such as **Railway**, **Koyeb**, or **Render** with a Java/JDK environment):
- **Build Command:**
  ```bash
  mkdir -p out && find src/main/java -name "*.java" > sources.txt && javac -d out @sources.txt && cp -r src/main/resources/* out/
  ```
- **Start Command:**
  ```bash
  java -cp out com.arinterior.Main
  ```

