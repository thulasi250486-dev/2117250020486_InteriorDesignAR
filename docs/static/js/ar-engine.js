/**
 * SpatiaAR — Live Camera + Hardware-Accelerated WebGL 3D Interior Engine
 * Works both with the live Java MVC server and static GitHub Pages hosting.
 */
(function () {
  const defaultItem = window.AR_SELECTED_ITEM || {
    id: "kitchen-island",
    categoryId: "kitchen",
    name: "Carrara Marble Kitchen Island",
    dimensions: "220 x 95 x 90 cm",
    material: "Carrara Marble & Matte Oak",
    imagePath: "./static/images/kitchen-island.svg",
    modelType: "kitchen-island",
    primaryColor: "#EDEAE4",
    secondaryColor: "#8B6242",
  };
  const initial = window.AR_INITIAL_STATE || {
    itemId: defaultItem.id,
    scale: 1.0,
    rotationY: 25.0,
    rotationX: 18.0,
    offsetX: 0.0,
    offsetY: 0.0,
  };

  async function resolveSelectedItem() {
    const params = new URLSearchParams(window.location.search);
    const requestedId = params.get("itemId");
    if (!requestedId || requestedId === defaultItem.id) {
      return defaultItem;
    }
    try {
      const res = await fetch("./api/items.json");
      if (res.ok) {
        const list = await res.json();
        const found = list.find((entry) => entry.id === requestedId);
        if (found) return found;
      }
    } catch {
      // Fallback to server-injected item
    }
    return defaultItem;
  }

  function hydrateHudForItem(item) {
    const thumb = document.querySelector(".ar-item-thumb");
    const catTag = document.querySelector(".ar-cat-tag");
    const titleEl = document.querySelector(".ar-item-meta h1");
    const specsEl = document.querySelector(".ar-item-meta small");
    const isStaticMode = window.location.hostname.endsWith("github.io") || window.location.pathname.endsWith(".html");

    if (thumb) {
      thumb.src = isStaticMode && item.imagePath.startsWith("/static/")
        ? "." + item.imagePath
        : item.imagePath;
      thumb.alt = item.name;
    }
    if (catTag) {
      const prettyCat = (item.categoryId || "interior").replace(/^\w/, (c) => c.toUpperCase());
      catTag.textContent = `${prettyCat} • 3D AR Model`;
    }
    if (titleEl) titleEl.textContent = item.name;
    if (specsEl) specsEl.textContent = `${item.dimensions} • ${item.material}`;

    document.title = `${item.name} — 3D AR Studio`;
    document.querySelectorAll(".switcher-chip").forEach((chip) => {
      const href = chip.getAttribute("href") || "";
      chip.classList.toggle("active", href.includes(`itemId=${item.id}`));
    });
  }

  function loadSavedLocalState(itemId) {
    try {
      const raw = localStorage.getItem(`spatia_ar_state_${itemId}`);
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  }

  function saveLocalState(state) {
    try {
      localStorage.setItem(
        `spatia_ar_state_${state.itemId}`,
        JSON.stringify({
          itemId: state.itemId,
          scale: state.scale,
          rotationY: state.rotationY,
          rotationX: state.rotationX,
          offsetX: state.offsetX,
          offsetY: state.offsetY,
        })
      );
    } catch {
      // Ignore storage quota errors
    }
  }

  function initStudio(item) {
    hydrateHudForItem(item);
    const localSaved = item.id !== defaultItem.id ? loadSavedLocalState(item.id) : null;
    const baseState = localSaved || initial;

    const state = {
      itemId: item.id,
      scale: Number(baseState.scale) || 1.0,
      rotationY: Number(baseState.rotationY) || 25.0,
      rotationX: Number(baseState.rotationX) || 18.0,
      offsetX: Number(baseState.offsetX) || 0.0,
      offsetY: Number(baseState.offsetY) || 0.0,
      dragMode: "rotate",
      cameraActive: false,
      stream: null,
    };

    const videoEl = document.getElementById("arCameraVideo");
    const backdropEl = document.getElementById("virtualRoomBackdrop");
    const uploadedRoomImg = document.getElementById("uploadedRoomImg");
    const roomPhotoInput = document.getElementById("roomPhotoInput");
    const canvas = document.getElementById("arWebglCanvas");
    const cameraStatusBadge = document.getElementById("cameraStatusBadge");
    const cameraStatusText = document.getElementById("cameraStatusText");
    const btnToggleCamera = document.getElementById("btnToggleCamera");
    const btnCameraLabel = document.getElementById("btnCameraLabel");

    const rotationSlider = document.getElementById("rotationSlider");
    const rotationReadout = document.getElementById("rotationReadout");
    const scaleReadout = document.getElementById("scaleReadout");
    const modeReadout = document.getElementById("modeReadout");

    const btnRotateLeft = document.getElementById("btnRotateLeft");
    const btnRotateRight = document.getElementById("btnRotateRight");
    const btnSizeDown = document.getElementById("btnSizeDown");
    const btnSizeUp = document.getElementById("btnSizeUp");
    const btnToggleDragMode = document.getElementById("btnToggleDragMode");
    const btnReset3D = document.getElementById("btnReset3D");
    const btnSaveState = document.getElementById("btnSaveState");
    const btnCaptureSnapshot = document.getElementById("btnCaptureSnapshot");

    // 1. LIVE AR CAMERA CONTROLLER
    async function startArCamera() {
      if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
        activateVirtualRoom("Camera API unavailable — Virtual Room Active");
        return;
      }
      try {
        stopCameraStream();
        const stream = await navigator.mediaDevices.getUserMedia({
          video: {
            facingMode: { ideal: "environment" },
            width: { ideal: 1280 },
            height: { ideal: 720 },
          },
          audio: false,
        });
        state.stream = stream;
        state.cameraActive = true;
        videoEl.srcObject = stream;
        await videoEl.play().catch(() => {});
        backdropEl.classList.remove("is-visible");
        cameraStatusBadge.classList.add("is-live");
        cameraStatusText.textContent = "Live AR Camera Active";
        btnCameraLabel.textContent = "Stop Camera";
      } catch {
        activateVirtualRoom("Virtual Room Mode (Allow Camera for Live AR)");
      }
    }

    function stopCameraStream() {
      if (state.stream) {
        state.stream.getTracks().forEach((t) => t.stop());
        state.stream = null;
      }
      state.cameraActive = false;
      videoEl.srcObject = null;
    }

    function activateVirtualRoom(statusMessage) {
      stopCameraStream();
      backdropEl.classList.add("is-visible");
      cameraStatusBadge.classList.remove("is-live");
      cameraStatusText.textContent = statusMessage;
      btnCameraLabel.textContent = "Enable Camera";
    }

    btnToggleCamera.addEventListener("click", () => {
      if (state.cameraActive) {
        activateVirtualRoom("Virtual Room Mode");
      } else {
        startArCamera();
      }
    });

    roomPhotoInput.addEventListener("change", (e) => {
      const file = e.target.files && e.target.files[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = () => {
        uploadedRoomImg.src = String(reader.result);
        uploadedRoomImg.classList.add("has-photo");
        activateVirtualRoom("Custom Room Photo Active");
      };
      reader.readAsDataURL(file);
    });

    // 2. WEBGL 3D RENDERING ENGINE
    const gl = canvas.getContext("webgl", {
      alpha: true,
      antialias: true,
      preserveDrawingBuffer: true,
    });

    if (!gl) {
      cameraStatusText.textContent = "WebGL unavailable in this browser";
      return;
    }

    const VERT_SRC = `
      attribute vec3 aPos;
      attribute vec3 aNormal;
      attribute vec3 aColor;
      uniform mat4 uMvp;
      uniform mat4 uModel;
      varying vec3 vNormal;
      varying vec3 vColor;
      void main() {
        gl_Position = uMvp * vec4(aPos, 1.0);
        vNormal = mat3(uModel) * aNormal;
        vColor = aColor;
      }
    `;

    const FRAG_SRC = `
      precision mediump float;
      varying vec3 vNormal;
      varying vec3 vColor;
      void main() {
        vec3 n = normalize(vNormal);
        vec3 light1 = normalize(vec3(0.55, 0.85, 0.65));
        vec3 light2 = normalize(vec3(-0.6, 0.35, -0.5));
        float diff1 = max(dot(n, light1), 0.0);
        float diff2 = max(dot(n, light2), 0.0) * 0.32;
        vec3 viewDir = vec3(0.0, 0.15, 1.0);
        vec3 halfDir = normalize(light1 + viewDir);
        float spec = pow(max(dot(n, halfDir), 0.0), 28.0) * 0.18;
        float ambient = 0.42;
        vec3 lit = vColor * (ambient + diff1 * 0.68 + diff2) + vec3(spec);
        gl_FragColor = vec4(lit, 1.0);
      }
    `;

    function compileShader(type, source) {
      const sh = gl.createShader(type);
      gl.shaderSource(sh, source);
      gl.compileShader(sh);
      return sh;
    }

    const program = gl.createProgram();
    gl.attachShader(program, compileShader(gl.VERTEX_SHADER, VERT_SRC));
    gl.attachShader(program, compileShader(gl.FRAGMENT_SHADER, FRAG_SRC));
    gl.linkProgram(program);
    gl.useProgram(program);

    const aPosLoc = gl.getAttribLocation(program, "aPos");
    const aNormLoc = gl.getAttribLocation(program, "aNormal");
    const aColLoc = gl.getAttribLocation(program, "aColor");
    const uMvpLoc = gl.getUniformLocation(program, "uMvp");
    const uModelLoc = gl.getUniformLocation(program, "uModel");

    function hexToRgb(hex) {
      const clean = (hex || "#cccccc").replace("#", "");
      const num = parseInt(clean, 16);
      return [((num >> 16) & 255) / 255, ((num >> 8) & 255) / 255, (num & 255) / 255];
    }

    function MeshBuilder() {
      this.positions = [];
      this.normals = [];
      this.colors = [];
    }

    MeshBuilder.prototype.pushTri = function (p1, p2, p3, n, rgb) {
      this.positions.push(p1[0], p1[1], p1[2], p2[0], p2[1], p2[2], p3[0], p3[1], p3[2]);
      this.normals.push(n[0], n[1], n[2], n[0], n[1], n[2], n[0], n[1], n[2]);
      this.colors.push(rgb[0], rgb[1], rgb[2], rgb[0], rgb[1], rgb[2], rgb[0], rgb[1], rgb[2]);
    };

    MeshBuilder.prototype.pushQuad = function (a, b, c, d, n, rgb) {
      this.pushTri(a, b, c, n, rgb);
      this.pushTri(a, c, d, n, rgb);
    };

    MeshBuilder.prototype.addBox = function (cx, cy, cz, w, h, d, hexColor) {
      const rgb = Array.isArray(hexColor) ? hexColor : hexToRgb(hexColor);
      const hw = w / 2, hh = h / 2, hd = d / 2;
      const x0 = cx - hw, x1 = cx + hw;
      const y0 = cy - hh, y1 = cy + hh;
      const z0 = cz - hd, z1 = cz + hd;
      this.pushQuad([x0, y0, z1], [x1, y0, z1], [x1, y1, z1], [x0, y1, z1], [0, 0, 1], rgb);
      this.pushQuad([x1, y0, z0], [x0, y0, z0], [x0, y1, z0], [x1, y1, z0], [0, 0, -1], rgb);
      this.pushQuad([x0, y1, z1], [x1, y1, z1], [x1, y1, z0], [x0, y1, z0], [0, 1, 0], rgb);
      this.pushQuad([x0, y0, z0], [x1, y0, z0], [x1, y0, z1], [x0, y0, z1], [0, -1, 0], rgb);
      this.pushQuad([x1, y0, z1], [x1, y0, z0], [x1, y1, z0], [x1, y1, z1], [1, 0, 0], rgb);
      this.pushQuad([x0, y0, z0], [x0, y0, z1], [x0, y1, z1], [x0, y1, z0], [-1, 0, 0], rgb);
    };

    MeshBuilder.prototype.addCylinder = function (cx, cy, cz, radius, height, segments, hexColor) {
      const rgb = Array.isArray(hexColor) ? hexColor : hexToRgb(hexColor);
      const y0 = cy - height / 2;
      const y1 = cy + height / 2;
      for (let i = 0; i < segments; i++) {
        const a0 = (i / segments) * Math.PI * 2;
        const a1 = ((i + 1) / segments) * Math.PI * 2;
        const x0 = cx + Math.cos(a0) * radius;
        const z0 = cz + Math.sin(a0) * radius;
        const x1 = cx + Math.cos(a1) * radius;
        const z1 = cz + Math.sin(a1) * radius;
        const nx = Math.cos((a0 + a1) / 2);
        const nz = Math.sin((a0 + a1) / 2);
        this.pushQuad([x0, y0, z0], [x1, y0, z1], [x1, y1, z1], [x0, y1, z0], [nx, 0, nz], rgb);
        this.pushTri([cx, y1, cz], [x0, y1, z0], [x1, y1, z1], [0, 1, 0], rgb);
        this.pushTri([cx, y0, cz], [x1, y0, z1], [x0, y0, z0], [0, -1, 0], rgb);
      }
    };

    MeshBuilder.prototype.addSphere = function (cx, cy, cz, radius, rings, sectors, hexColor) {
      const rgb = Array.isArray(hexColor) ? hexColor : hexToRgb(hexColor);
      for (let r = 0; r < rings; r++) {
        const t0 = (r / rings) * Math.PI;
        const t1 = ((r + 1) / rings) * Math.PI;
        for (let s = 0; s < sectors; s++) {
          const p0 = (s / sectors) * Math.PI * 2;
          const p1 = ((s + 1) / sectors) * Math.PI * 2;
          const pt = (t, p) => [
            cx + radius * Math.sin(t) * Math.cos(p),
            cy + radius * Math.cos(t),
            cz + radius * Math.sin(t) * Math.sin(p),
          ];
          const a = pt(t0, p0), b = pt(t1, p0), c = pt(t1, p1), d = pt(t0, p1);
          const n = [
            Math.sin((t0 + t1) / 2) * Math.cos((p0 + p1) / 2),
            Math.cos((t0 + t1) / 2),
            Math.sin((t0 + t1) / 2) * Math.sin((p0 + p1) / 2),
          ];
          this.pushQuad(a, b, c, d, n, rgb);
        }
      }
    };

    function buildFurnitureMesh(modelType) {
      const m = new MeshBuilder();
      const MARBLE = "#EFECE6";
      const MARBLE_DARK = "#D9D3C8";
      const OAK = "#9C6D46";
      const OAK_DARK = "#6F4B2E";
      const WALNUT = "#5C3D28";
      const BRASS = "#C89F48";
      const STEEL = "#2E3036";
      const CHROME = "#CBD5E1";
      const LINEN = "#E8E2D7";
      const LINEN_DARK = "#D4CCB9";

      switch (modelType) {
        case "kitchen-island":
          m.addBox(0, 0.05, 0, 1.56, 0.1, 0.72, STEEL);
          m.addBox(0, 0.43, 0, 1.66, 0.66, 0.82, OAK);
          for (let i = -6; i <= 6; i++) {
            m.addBox(i * 0.11, 0.43, 0.415, 0.03, 0.56, 0.02, OAK_DARK);
          }
          m.addBox(0, 0.8, 0, 1.84, 0.08, 0.96, MARBLE);
          m.addBox(-0.88, 0.42, 0, 0.08, 0.76, 0.96, MARBLE_DARK);
          m.addBox(0.88, 0.42, 0, 0.08, 0.76, 0.96, MARBLE_DARK);
          m.addBox(-0.35, 0.845, 0.05, 0.44, 0.02, 0.34, "#94A3B8");
          m.addCylinder(-0.35, 0.96, -0.18, 0.02, 0.24, 10, CHROME);
          m.addBox(-0.35, 1.07, -0.1, 0.035, 0.035, 0.16, CHROME);
          [-0.42, 0.42].forEach((sx) => {
            m.addCylinder(sx, 0.54, 0.62, 0.18, 0.06, 14, LINEN);
            m.addBox(sx - 0.11, 0.27, 0.52, 0.035, 0.52, 0.035, STEEL);
            m.addBox(sx + 0.11, 0.27, 0.52, 0.035, 0.52, 0.035, STEEL);
            m.addBox(sx - 0.11, 0.27, 0.72, 0.035, 0.52, 0.035, STEEL);
            m.addBox(sx + 0.11, 0.27, 0.72, 0.035, 0.52, 0.035, STEEL);
            m.addBox(sx, 0.18, 0.62, 0.24, 0.02, 0.22, BRASS);
          });
          break;
        case "kitchen-cabinet":
          m.addBox(0, 0.36, 0, 1.85, 0.72, 0.58, WALNUT);
          m.addBox(0, 0.75, 0, 1.88, 0.06, 0.62, MARBLE);
          m.addBox(0, 0.36, 0.3, 0.62, 0.54, 0.03, STEEL);
          m.addBox(0, 0.56, 0.32, 0.5, 0.025, 0.02, CHROME);
          m.addBox(0, 1.02, -0.26, 1.85, 0.48, 0.06, "#DDD8CE");
          m.addBox(-0.62, 1.54, -0.06, 0.6, 0.58, 0.42, WALNUT);
          m.addBox(0.62, 1.54, -0.06, 0.6, 0.58, 0.42, WALNUT);
          m.addBox(0, 1.44, -0.04, 0.52, 0.22, 0.44, CHROME);
          m.addBox(0, 1.72, -0.14, 0.26, 0.36, 0.24, CHROME);
          break;
        case "kitchen-barstool":
          m.addBox(-0.19, 0.36, -0.19, 0.05, 0.72, 0.05, OAK_DARK);
          m.addBox(0.19, 0.36, -0.19, 0.05, 0.72, 0.05, OAK_DARK);
          m.addBox(-0.19, 0.36, 0.19, 0.05, 0.72, 0.05, OAK_DARK);
          m.addBox(0.19, 0.36, 0.19, 0.05, 0.72, 0.05, OAK_DARK);
          m.addCylinder(0, 0.24, 0, 0.23, 0.03, 18, BRASS);
          m.addCylinder(0, 0.74, 0, 0.28, 0.09, 20, LINEN);
          m.addBox(-0.18, 0.94, -0.22, 0.05, 0.36, 0.05, OAK_DARK);
          m.addBox(0.18, 0.94, -0.22, 0.05, 0.36, 0.05, OAK_DARK);
          m.addBox(0, 1.06, -0.22, 0.46, 0.22, 0.07, LINEN_DARK);
          break;
        case "dining-table":
          m.addBox(0, 0.68, 0, 1.75, 0.07, 0.96, OAK);
          m.addBox(-0.74, 0.34, -0.36, 0.07, 0.66, 0.07, OAK_DARK);
          m.addBox(0.74, 0.34, -0.36, 0.07, 0.66, 0.07, OAK_DARK);
          m.addBox(-0.74, 0.34, 0.36, 0.07, 0.66, 0.07, OAK_DARK);
          m.addBox(0.74, 0.34, 0.36, 0.07, 0.66, 0.07, OAK_DARK);
          m.addCylinder(0, 0.75, 0, 0.16, 0.07, 16, "#F5F5F4");
          [
            [-0.45, -0.62, 1],
            [0.45, -0.62, 1],
            [-0.45, 0.62, -1],
            [0.45, 0.62, -1],
          ].forEach(([cx, cz, dir]) => {
            m.addBox(cx, 0.42, cz, 0.38, 0.06, 0.38, LINEN);
            m.addBox(cx, 0.68, cz - dir * 0.16, 0.38, 0.44, 0.06, LINEN_DARK);
            m.addBox(cx - 0.15, 0.21, cz - 0.15, 0.04, 0.42, 0.04, OAK_DARK);
            m.addBox(cx + 0.15, 0.21, cz - 0.15, 0.04, 0.42, 0.04, OAK_DARK);
            m.addBox(cx - 0.15, 0.21, cz + 0.15, 0.04, 0.42, 0.04, OAK_DARK);
            m.addBox(cx + 0.15, 0.21, cz + 0.15, 0.04, 0.42, 0.04, OAK_DARK);
          });
          break;
        case "dining-sideboard":
          [-0.7, 0, 0.7].forEach((lx) => {
            m.addCylinder(lx, 0.11, -0.16, 0.025, 0.22, 10, BRASS);
            m.addCylinder(lx, 0.11, 0.16, 0.025, 0.22, 10, BRASS);
          });
          m.addBox(0, 0.54, 0, 1.64, 0.64, 0.44, WALNUT);
          [-0.52, 0, 0.52].forEach((dx) => {
            m.addBox(dx, 0.54, 0.225, 0.46, 0.54, 0.02, OAK_DARK);
            m.addBox(dx + 0.16, 0.56, 0.24, 0.025, 0.14, 0.02, BRASS);
          });
          m.addCylinder(-0.5, 0.99, 0, 0.08, 0.26, 14, LINEN);
          m.addSphere(0.45, 0.93, 0, 0.08, 8, 12, "#B45309");
          break;
        case "dining-chandelier":
          m.addCylinder(0, 1.48, 0, 0.16, 0.05, 16, BRASS);
          m.addCylinder(0, 1.12, 0, 0.025, 0.72, 10, BRASS);
          m.addBox(0, 0.78, 0, 1.28, 0.03, 0.03, BRASS);
          m.addBox(0, 0.78, 0, 0.03, 0.03, 1.28, BRASS);
          m.addSphere(-0.64, 0.78, 0, 0.16, 10, 14, "#FFFBEB");
          m.addSphere(0.64, 0.78, 0, 0.16, 10, 14, "#FFFBEB");
          m.addSphere(0, 0.78, -0.64, 0.15, 10, 14, "#FEF3C7");
          m.addSphere(0, 0.78, 0.64, 0.15, 10, 14, "#FEF3C7");
          m.addSphere(0, 0.54, 0, 0.19, 10, 16, "#FFFBEB");
          break;
        case "living-sofa":
          [-0.92, 0.92].forEach((lx) => {
            m.addBox(lx, 0.08, -0.32, 0.06, 0.16, 0.06, WALNUT);
            m.addBox(lx, 0.08, 0.32, 0.06, 0.16, 0.06, WALNUT);
          });
          m.addBox(0, 0.2, 0, 2.04, 0.12, 0.82, WALNUT);
          [-0.6, 0, 0.6].forEach((cx) => {
            m.addBox(cx, 0.36, 0.04, 0.58, 0.2, 0.72, LINEN);
            m.addBox(cx, 0.64, -0.26, 0.58, 0.4, 0.2, LINEN_DARK);
          });
          m.addBox(-0.96, 0.46, 0, 0.16, 0.44, 0.82, LINEN_DARK);
          m.addBox(0.96, 0.46, 0, 0.16, 0.44, 0.82, LINEN_DARK);
          m.addBox(0, 0.52, -0.38, 2.04, 0.56, 0.08, LINEN_DARK);
          m.addBox(-0.72, 0.54, -0.06, 0.22, 0.22, 0.1, "#B45309");
          break;
        case "living-coffee-table":
          m.addCylinder(-0.34, 0.2, 0, 0.2, 0.4, 18, "#C7BBA8");
          m.addCylinder(0.34, 0.2, 0.06, 0.18, 0.4, 18, "#B8AC99");
          m.addCylinder(0, 0.44, 0, 0.82, 0.08, 28, "#EAE3D5");
          m.addBox(-0.24, 0.51, 0.12, 0.32, 0.06, 0.24, STEEL);
          m.addCylinder(0.24, 0.52, -0.1, 0.13, 0.08, 14, "#B45309");
          break;
        case "living-armchair":
          m.addBox(-0.34, 0.16, -0.32, 0.06, 0.32, 0.06, WALNUT);
          m.addBox(0.34, 0.16, -0.32, 0.06, 0.32, 0.06, WALNUT);
          m.addBox(-0.34, 0.16, 0.32, 0.06, 0.32, 0.06, WALNUT);
          m.addBox(0.34, 0.16, 0.32, 0.06, 0.32, 0.06, WALNUT);
          m.addBox(0, 0.38, 0, 0.78, 0.16, 0.76, "#F3EFE6");
          m.addBox(0, 0.7, -0.32, 0.78, 0.52, 0.16, "#E7E0D3");
          m.addBox(-0.34, 0.58, 0, 0.14, 0.34, 0.72, "#E7E0D3");
          m.addBox(0.34, 0.58, 0, 0.14, 0.34, 0.72, "#E7E0D3");
          break;
        case "bedroom-bed":
          m.addBox(0, 0.62, -0.78, 2.08, 0.96, 0.1, OAK_DARK);
          m.addBox(0, 0.66, -0.71, 1.38, 0.64, 0.06, LINEN);
          m.addBox(-0.96, 0.25, -0.56, 0.36, 0.42, 0.36, OAK);
          m.addBox(0.96, 0.25, -0.56, 0.36, 0.42, 0.36, OAK);
          m.addBox(0, 0.2, 0.04, 1.46, 0.16, 1.62, OAK_DARK);
          m.addBox(0, 0.38, 0.04, 1.38, 0.22, 1.54, "#F5F3EE");
          m.addBox(0, 0.41, 0.28, 1.42, 0.22, 1.06, LINEN_DARK);
          m.addBox(-0.34, 0.54, -0.48, 0.52, 0.12, 0.32, "#FFFFFF");
          m.addBox(0.34, 0.54, -0.48, 0.52, 0.12, 0.32, "#FFFFFF");
          break;
        case "bedroom-wardrobe":
          m.addBox(-0.56, 0.06, -0.22, 0.08, 0.12, 0.08, STEEL);
          m.addBox(0.56, 0.06, -0.22, 0.08, 0.12, 0.08, STEEL);
          m.addBox(-0.56, 0.06, 0.22, 0.08, 0.12, 0.08, STEEL);
          m.addBox(0.56, 0.06, 0.22, 0.08, 0.12, 0.08, STEEL);
          m.addBox(0, 0.94, 0, 1.32, 1.66, 0.56, "#374151");
          m.addBox(-0.32, 0.94, 0.285, 0.56, 1.52, 0.02, "#6B7280");
          m.addBox(0.32, 0.94, 0.285, 0.56, 1.52, 0.02, "#6B7280");
          m.addBox(-0.07, 0.96, 0.3, 0.03, 0.36, 0.02, BRASS);
          m.addBox(0.07, 0.96, 0.3, 0.03, 0.36, 0.02, BRASS);
          break;
        case "office-desk":
          m.addBox(0, 0.68, 0, 1.66, 0.07, 0.78, OAK);
          m.addBox(-0.74, 0.34, -0.32, 0.06, 0.68, 0.06, STEEL);
          m.addBox(-0.74, 0.34, 0.32, 0.06, 0.68, 0.06, STEEL);
          m.addBox(0.54, 0.36, 0, 0.46, 0.6, 0.68, WALNUT);
          m.addBox(0, 0.76, -0.18, 0.26, 0.03, 0.16, STEEL);
          m.addBox(0, 0.88, -0.22, 0.06, 0.24, 0.04, STEEL);
          m.addBox(0, 1.06, -0.19, 0.78, 0.44, 0.04, "#18181B");
          m.addBox(0, 1.06, -0.165, 0.72, 0.38, 0.01, "#3B82F6");
          break;
        case "office-bookshelf":
          [-0.58, 0, 0.58].forEach((ux) => {
            m.addBox(ux, 0.85, -0.18, 0.04, 1.68, 0.04, STEEL);
            m.addBox(ux, 0.85, 0.18, 0.04, 1.68, 0.04, STEEL);
          });
          [0.12, 0.48, 0.84, 1.2, 1.56].forEach((sy) => {
            m.addBox(0, sy, 0, 1.24, 0.045, 0.4, OAK);
          });
          m.addBox(-0.36, 1.34, 0, 0.07, 0.22, 0.22, "#B45309");
          m.addBox(-0.27, 1.32, 0, 0.06, 0.18, 0.22, "#52525B");
          m.addBox(-0.19, 1.35, 0, 0.07, 0.24, 0.22, "#0F766E");
          m.addSphere(0.32, 0.96, 0, 0.1, 8, 12, LINEN);
          m.addBox(0.28, 0.62, 0, 0.32, 0.22, 0.24, WALNUT);
          break;
        case "bath-vanity":
          m.addBox(0, 0.56, 0, 1.36, 0.46, 0.54, OAK);
          for (let i = -5; i <= 5; i++) {
            m.addBox(i * 0.11, 0.56, 0.275, 0.025, 0.38, 0.015, OAK_DARK);
          }
          m.addBox(0, 0.81, 0, 1.4, 0.05, 0.58, "#F5F5F4");
          m.addBox(0, 0.9, 0.02, 0.58, 0.13, 0.38, "#FFFFFF");
          m.addCylinder(0, 0.96, -0.2, 0.022, 0.2, 10, STEEL);
          m.addBox(0, 1.05, -0.14, 0.03, 0.03, 0.14, STEEL);
          m.addBox(0, 1.38, -0.24, 0.72, 0.72, 0.04, "#CBD5E1");
          m.addBox(0, 1.38, -0.215, 0.64, 0.64, 0.01, "#E2E8F0");
          break;
        default:
          m.addBox(0, 0.45, 0, 1.0, 0.9, 1.0, item.primaryColor || OAK);
      }

      if (modelType !== "dining-chandelier") {
        m.addCylinder(0, 0.004, 0, 1.15, 0.008, 32, "#2A2E37");
      }

      return {
        positions: new Float32Array(m.positions),
        normals: new Float32Array(m.normals),
        colors: new Float32Array(m.colors),
        vertexCount: m.positions.length / 3,
      };
    }

    const mesh = buildFurnitureMesh(item.modelType);

    function createAttribBuffer(data, loc) {
      const buf = gl.createBuffer();
      gl.bindBuffer(gl.ARRAY_BUFFER, buf);
      gl.bufferData(gl.ARRAY_BUFFER, data, gl.STATIC_DRAW);
      gl.enableVertexAttribArray(loc);
      gl.vertexAttribPointer(loc, 3, gl.FLOAT, false, 0, 0);
      return buf;
    }

    createAttribBuffer(mesh.positions, aPosLoc);
    createAttribBuffer(mesh.normals, aNormLoc);
    createAttribBuffer(mesh.colors, aColLoc);

    function mat4Perspective(fovRad, aspect, near, far) {
      const f = 1.0 / Math.tan(fovRad / 2);
      const nf = 1 / (near - far);
      return new Float32Array([
        f / aspect, 0, 0, 0,
        0, f, 0, 0,
        0, 0, (far + near) * nf, -1,
        0, 0, 2 * far * near * nf, 0,
      ]);
    }

    function mat4Multiply(a, b) {
      const out = new Float32Array(16);
      for (let c = 0; c < 4; c++) {
        for (let r = 0; r < 4; r++) {
          out[c * 4 + r] =
            a[0 * 4 + r] * b[c * 4 + 0] +
            a[1 * 4 + r] * b[c * 4 + 1] +
            a[2 * 4 + r] * b[c * 4 + 2] +
            a[3 * 4 + r] * b[c * 4 + 3];
        }
      }
      return out;
    }

    function mat4Transform(tx, ty, tz, rxDeg, ryDeg, scale) {
      const rx = (rxDeg * Math.PI) / 180;
      const ry = (ryDeg * Math.PI) / 180;
      const cx = Math.cos(rx), sx = Math.sin(rx);
      const cy = Math.cos(ry), sy = Math.sin(ry);
      const rotY = new Float32Array([
        cy, 0, -sy, 0,
        0, 1, 0, 0,
        sy, 0, cy, 0,
        0, 0, 0, 1,
      ]);
      const rotX = new Float32Array([
        1, 0, 0, 0,
        0, cx, sx, 0,
        0, -sx, cx, 0,
        0, 0, 0, 1,
      ]);
      const scl = new Float32Array([
        scale, 0, 0, 0,
        0, scale, 0, 0,
        0, 0, scale, 0,
        0, 0, 0, 1,
      ]);
      const trn = new Float32Array([
        1, 0, 0, 0,
        0, 1, 0, 0,
        0, 0, 1, 0,
        tx, ty, tz, 1,
      ]);
      return mat4Multiply(trn, mat4Multiply(rotX, mat4Multiply(rotY, scl)));
    }

    function resizeCanvas() {
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      const w = Math.floor(canvas.clientWidth * dpr);
      const h = Math.floor(canvas.clientHeight * dpr);
      if (canvas.width !== w || canvas.height !== h) {
        canvas.width = w;
        canvas.height = h;
      }
      gl.viewport(0, 0, canvas.width, canvas.height);
    }

    function renderFrame() {
      resizeCanvas();
      gl.enable(gl.DEPTH_TEST);
      gl.clearColor(0, 0, 0, 0);
      gl.clear(gl.COLOR_BUFFER_BIT | gl.DEPTH_BUFFER_BIT);

      const aspect = canvas.width / Math.max(1, canvas.height);
      const proj = mat4Perspective((46 * Math.PI) / 180, aspect, 0.1, 30.0);
      const tx = state.offsetX * 2.8;
      const ty = -0.58 - state.offsetY * 2.1;
      const tz = -3.45;
      const model = mat4Transform(tx, ty, tz, state.rotationX, state.rotationY, state.scale);
      const mvp = mat4Multiply(proj, model);

      gl.uniformMatrix4fv(uMvpLoc, false, mvp);
      gl.uniformMatrix4fv(uModelLoc, false, model);
      gl.drawArrays(gl.TRIANGLES, 0, mesh.vertexCount);

      requestAnimationFrame(renderFrame);
    }

    // 3. UI & TRANSFORM CONTROLS (ROTATE, -SIZE, +SIZE)
    function clamp(v, min, max) {
      return Math.max(min, Math.min(max, v));
    }

    function normalizeDeg(deg) {
      const m = deg % 360;
      return m < 0 ? m + 360 : m;
    }

    function syncHudReadouts() {
      const roundedDeg = Math.round(state.rotationY);
      rotationReadout.textContent = roundedDeg + "°";
      rotationSlider.value = String(roundedDeg);
      scaleReadout.textContent = Math.round(state.scale * 100) + "%";
      modeReadout.textContent = state.dragMode === "rotate" ? "Rotate Drag" : "Move Position";
      btnToggleDragMode.classList.toggle("is-active", state.dragMode === "move");
    }

    function adjustRotation(deltaDeg) {
      state.rotationY = normalizeDeg(state.rotationY + deltaDeg);
      syncHudReadouts();
    }

    function adjustScale(deltaScale) {
      state.scale = clamp(Number((state.scale + deltaScale).toFixed(2)), 0.35, 2.4);
      syncHudReadouts();
    }

    let spinTimer = null;
    function bindSpinButton(btn, stepDeg) {
      const startSpin = () => {
        adjustRotation(stepDeg);
        clearInterval(spinTimer);
        spinTimer = setInterval(() => adjustRotation(stepDeg * 0.35), 40);
      };
      const stopSpin = () => {
        clearInterval(spinTimer);
        spinTimer = null;
      };
      btn.addEventListener("pointerdown", startSpin);
      window.addEventListener("pointerup", stopSpin);
      window.addEventListener("pointercancel", stopSpin);
    }

    bindSpinButton(btnRotateLeft, -15);
    bindSpinButton(btnRotateRight, 15);

    rotationSlider.addEventListener("input", () => {
      state.rotationY = Number(rotationSlider.value);
      syncHudReadouts();
    });

    btnSizeDown.addEventListener("click", () => adjustScale(-0.12));
    btnSizeUp.addEventListener("click", () => adjustScale(0.12));

    btnToggleDragMode.addEventListener("click", () => {
      state.dragMode = state.dragMode === "rotate" ? "move" : "rotate";
      syncHudReadouts();
    });

    btnReset3D.addEventListener("click", () => {
      state.scale = 1.0;
      state.rotationY = 25.0;
      state.rotationX = 18.0;
      state.offsetX = 0.0;
      state.offsetY = 0.0;
      syncHudReadouts();
    });

    let dragging = false;
    let lastX = 0;
    let lastY = 0;

    canvas.addEventListener("pointerdown", (e) => {
      dragging = true;
      lastX = e.clientX;
      lastY = e.clientY;
      canvas.setPointerCapture(e.pointerId);
    });

    canvas.addEventListener("pointermove", (e) => {
      if (!dragging) return;
      const dx = e.clientX - lastX;
      const dy = e.clientY - lastY;
      lastX = e.clientX;
      lastY = e.clientY;

      if (state.dragMode === "rotate") {
        state.rotationY = normalizeDeg(state.rotationY + dx * 0.65);
        state.rotationX = clamp(state.rotationX + dy * 0.35, -35, 55);
      } else {
        state.offsetX = clamp(state.offsetX + dx / Math.max(300, canvas.clientWidth), -0.45, 0.45);
        state.offsetY = clamp(state.offsetY + dy / Math.max(300, canvas.clientHeight), -0.45, 0.45);
      }
      syncHudReadouts();
    });

    canvas.addEventListener("pointerup", () => {
      dragging = false;
    });

    canvas.addEventListener(
      "wheel",
      (e) => {
        e.preventDefault();
        adjustScale(e.deltaY < 0 ? 0.08 : -0.08);
      },
      { passive: false }
    );

    btnSaveState.addEventListener("click", async () => {
      const orig = btnSaveState.textContent;
      btnSaveState.textContent = "Saving…";
      saveLocalState(state);
      try {
        const res = await fetch("/api/ar-state", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            itemId: state.itemId,
            scale: state.scale,
            rotationY: state.rotationY,
            rotationX: state.rotationX,
            offsetX: state.offsetX,
            offsetY: state.offsetY,
          }),
        });
        btnSaveState.textContent = res.ok ? "Saved!" : "Saved Locally";
      } catch {
        btnSaveState.textContent = "Saved Locally";
      }
      setTimeout(() => {
        btnSaveState.textContent = orig;
      }, 1400);
    });

    btnCaptureSnapshot.addEventListener("click", () => {
      const out = document.createElement("canvas");
      out.width = canvas.width || 1280;
      out.height = canvas.height || 720;
      const ctx = out.getContext("2d");

      if (state.cameraActive && videoEl.readyState >= 2) {
        ctx.drawImage(videoEl, 0, 0, out.width, out.height);
      } else if (uploadedRoomImg.classList.contains("has-photo") && uploadedRoomImg.complete) {
        ctx.drawImage(uploadedRoomImg, 0, 0, out.width, out.height);
      } else {
        const grad = ctx.createLinearGradient(0, 0, 0, out.height);
        grad.addColorStop(0, "#2f3440");
        grad.addColorStop(1, "#14161c");
        ctx.fillStyle = grad;
        ctx.fillRect(0, 0, out.width, out.height);
      }
      ctx.drawImage(canvas, 0, 0, out.width, out.height);

      const link = document.createElement("a");
      link.download = `spatia-ar-${state.itemId}.png`;
      link.href = out.toDataURL("image/png");
      link.click();
    });

    syncHudReadouts();
    startArCamera();
    requestAnimationFrame(renderFrame);
  }

  resolveSelectedItem().then(initStudio);
})();
