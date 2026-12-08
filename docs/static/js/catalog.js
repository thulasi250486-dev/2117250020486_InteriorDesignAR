/**
 * Client-side catalog filter & live search complementing the Java MVC server routes
 * and static GitHub Pages (github.io) navigation.
 */
(function () {
  const pillsContainer = document.getElementById("categoryPills");
  const searchInput = document.getElementById("catalogSearchInput");
  const itemsGrid = document.getElementById("itemsGrid");
  const visibleCount = document.getElementById("visibleCount");

  if (!pillsContainer || !itemsGrid) return;

  const urlParams = new URLSearchParams(window.location.search);
  let activeCategory = urlParams.get("category") || "all";

  const initialActive = pillsContainer.querySelector(".cat-pill.active");
  if (!urlParams.has("category") && initialActive) {
    activeCategory = initialActive.dataset.category || "all";
  } else {
    pillsContainer.querySelectorAll(".cat-pill").forEach((b) => {
      b.classList.toggle("active", (b.dataset.category || "all") === activeCategory);
    });
  }

  if (searchInput && urlParams.get("q")) {
    searchInput.value = urlParams.get("q");
  }

  function applyFilters() {
    const query = (searchInput ? searchInput.value : "").trim().toLowerCase();
    const cards = itemsGrid.querySelectorAll(".item-card");
    let shown = 0;

    cards.forEach((card) => {
      const cat = card.dataset.category || "";
      const name = card.dataset.name || "";
      const material = card.dataset.material || "";
      const matchCat = activeCategory === "all" || cat === activeCategory;
      const matchSearch = !query || name.includes(query) || material.includes(query) || cat.includes(query);

      if (matchCat && matchSearch) {
        card.style.display = "";
        shown++;
      } else {
        card.style.display = "none";
      }
    });

    if (visibleCount) {
      visibleCount.textContent = String(shown);
    }
  }

  pillsContainer.addEventListener("click", (e) => {
    const btn = e.target.closest(".cat-pill");
    if (!btn) return;

    pillsContainer.querySelectorAll(".cat-pill").forEach((b) => b.classList.remove("active"));
    btn.classList.add("active");
    activeCategory = btn.dataset.category || "all";
    applyFilters();
  });

  if (searchInput) {
    searchInput.addEventListener("input", applyFilters);
  }

  applyFilters();
})();
