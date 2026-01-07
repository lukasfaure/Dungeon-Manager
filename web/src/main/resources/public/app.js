const state = {
  selectedTile: "FloorTile",
  mode: "place",
  isDragging: false,
  dungeon: { width: 0, height: 0, rows: [] },
  actionsSinceSync: 0,
  syncEvery: 25
};
let zoomLevel = 1;
let baseZoom = 1;
let zoomEndTimer = 0;
const TILE_BASE = 40;
const ZOOM_MIN = 0.5;
const ZOOM_MAX = 2.5;

const ZOOM_STEP = 0.15;
const ZOOM_END_DELAY = 120;
function showToast(message, type = "info") {
  const container = document.getElementById("toast-container");
  if (!container) return;
  const toast = document.createElement("div");
  toast.className = `toast ${type}`;
  toast.textContent = message;
  container.appendChild(toast);
  setTimeout(() => {
    toast.style.animation = "fadeOut 0.3s forwards";
    setTimeout(() => toast.remove(), 300);
  }, 3000);
}

function log(msg) {
  const el = document.getElementById("apiMessage");
  if (!el) return;
  const time = new Date().toLocaleTimeString();
  el.innerHTML = `[${time}] ${msg}<br>` + el.innerHTML;
}

function updateStatus(msg) {
  const el = document.getElementById("status");
  if (el) el.textContent = msg;
}

function setMode(newMode) {
  state.mode = newMode;
  document.querySelectorAll(".btn-mode").forEach(btn => {
    btn.classList.toggle("active", btn.dataset.mode === newMode);
  });
}

function setSelectedTile(tileName) {
  state.selectedTile = tileName;
  document.querySelectorAll(".btn-tile").forEach(btn => {
    btn.classList.toggle("active", btn.dataset.tile === tileName);
  });
}

function getTileClassFromSymbol(sym) {
  switch (sym) {
    case "#": return "WallTile";
    case ".": return "FloorTile";
    case "X": return "TrapTile";
    case "E": return "EntryTile";
    case "T": return "TreasureTile";
    default: return "FloorTile";
  }
}

const CELL_INNER_HTML = `
  <div class="face face-floor"></div>
  <div class="face face-top"></div>
  <div class="face face-front"></div>
  <div class="face face-back"></div>
  <div class="face face-right"></div>
  <div class="face face-left"></div>
  <div class="occupant-container"></div>
`;

function createCellElement(x, y) {
  const cell = document.createElement("div");
  cell.className = "cell";
  cell.id = `cell-${x}-${y}`;
  cell.dataset.x = String(x);
  cell.dataset.y = String(y);
  cell.innerHTML = CELL_INNER_HTML;
  return cell;
}

function setCharInDungeon(x, y, ch) {
  const rows = state.dungeon.rows;
  const row = rows[y];
  if (!row) return;
  rows[y] = row.substring(0, x) + ch + row.substring(x + 1);
}

function applyCellFromSymbol(cell, sym) {
  const container = cell.querySelector(".occupant-container");
  if (container) container.textContent = "";

  if (sym === "H") {
    cell.dataset.type = "FloorTile";
    if (container) {
      const hero = document.createElement("div");
      hero.className = "billboard occupant-hero";
      container.appendChild(hero);
    }
    return;
  }

  if (sym === "M") {
    cell.dataset.type = "FloorTile";
    if (container) {
      const monster = document.createElement("div");
      monster.className = "billboard occupant-monster";
      container.appendChild(monster);
    }
    return;
  }

  cell.dataset.type = getTileClassFromSymbol(sym);
}

function patchCell(x, y, sym) {
  setCharInDungeon(x, y, sym);
  const cell = document.getElementById(`cell-${x}-${y}`);
  if (!cell) return;
  applyCellFromSymbol(cell, sym);
}

async function loadDungeon() {
  updateStatus("Synchronisation...");
  try {
    const res = await fetch("/api/dungeon");
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();
    state.dungeon.width = data.width;
    state.dungeon.height = data.height;
    state.dungeon.rows = Array.isArray(data.rows) ? data.rows.slice() : [];
    renderGridFromCache();
    state.actionsSinceSync = 0;
    updateStatus(`Connecté. Taille: ${data.width}x${data.height}`);
  } catch (e) {
    updateStatus("Erreur de connexion");
    showToast("Impossible de charger le donjon", "error");
    console.error(e);
  }
}

function renderGridFromCache() {
  const grid = document.getElementById("grid");
  if (!grid) return;

  const { width, height, rows } = state.dungeon;

  grid.style.gridTemplateColumns = `repeat(${width}, var(--s))`;
  grid.style.gridTemplateRows = `repeat(${height}, var(--s))`;

  const frag = document.createDocumentFragment();

  for (let y = 0; y < height; y++) {
    const rowStr = rows[y] || "";
    for (let x = 0; x < width; x++) {
      const sym = rowStr[x] ?? ".";
      const cell = createCellElement(x, y);
      applyCellFromSymbol(cell, sym);
      frag.appendChild(cell);
    }
  }

  grid.replaceChildren(frag);
}

function tileToSymbol(tileName) {
  switch (tileName) {
    case "WallTile": return "#";
    case "FloorTile": return ".";
    case "TrapTile": return "X";
    case "EntryTile": return "E";
    case "TreasureTile": return "T";
    default: return ".";
  }
}

function needsFullRefresh(isDelete) {
  if (isDelete) return false;
  return state.selectedTile === "EntryTile" || state.selectedTile === "TreasureTile";
}

let refreshInFlight = false;
async function refreshNow() {
  if (refreshInFlight) return;
  refreshInFlight = true;
  try {
    await loadDungeon();
  } finally {
    refreshInFlight = false;
  }
}

async function sendAction(x, y, isDelete = false) {
  const url = isDelete ? `/api/tiles?x=${x}&y=${y}` : "/api/tiles";
  const method = isDelete ? "DELETE" : "POST";
  const payload = { x, y, ...(isDelete ? {} : { tile: state.selectedTile }) };

  try {
    const res = await fetch(url, isDelete ? { method } : {
      method,
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });

    const result = await res.json();

    if (!result.success) {
      log(`${method} [${x},${y}] : ERREUR ${result.errorCode}`);
      showToast(result.message || "Action impossible", "error");
      return;
    }

    log(`${method} [${x},${y}] : OK`);

    const sym =
      result?.cell?.sym ??
      result?.sym ??
      (isDelete ? "." : tileToSymbol(state.selectedTile));

    patchCell(x, y, sym);

    if (needsFullRefresh(isDelete)) {
      refreshNow();
      return;
    }

    state.actionsSinceSync++;
    if (state.syncEvery > 0 && state.actionsSinceSync >= state.syncEvery) {
      await loadDungeon();
    }
  } catch (e) {
    log("Erreur réseau");
    console.error(e);
  }
}

function scheduleZoomEnd() {
  if (zoomEndTimer) clearTimeout(zoomEndTimer);
  zoomEndTimer = window.setTimeout(snapZoom, ZOOM_END_DELAY);
}

function snapZoom() {
  baseZoom = zoomLevel;
  const container = document.querySelector(".dungeon-container");
  if (!container) return;
  const size = TILE_BASE * baseZoom;
  container.style.setProperty("--s", `${size}px`);
  container.style.setProperty("--h", `${size}px`);
  container.style.setProperty("--zoom", "1");
}

function applyZoom() {
  const container = document.querySelector(".dungeon-container");
  if (!container) return;
  const scale = zoomLevel / baseZoom;
  container.style.setProperty("--zoom", String(scale));
}

function bindEvents() {
  document.getElementById("modePlace")?.addEventListener("click", () => setMode("place"));
  document.getElementById("modeRemove")?.addEventListener("click", () => setMode("remove"));

  document.querySelectorAll(".btn-tile").forEach(btn => {
    btn.addEventListener("click", () => setSelectedTile(btn.dataset.tile));
  });

  document.getElementById("reload")?.addEventListener("click", loadDungeon);

  document.getElementById("zoomIn")?.addEventListener("click", () => {
    zoomLevel = Math.min(ZOOM_MAX, zoomLevel + ZOOM_STEP);
    applyZoom();
    scheduleZoomEnd();
  });
  document.getElementById("zoomOut")?.addEventListener("click", () => {
    zoomLevel = Math.max(ZOOM_MIN, zoomLevel - ZOOM_STEP);
    applyZoom();
    scheduleZoomEnd();
  });
  document.getElementById("zoomReset")?.addEventListener("click", () => {
    zoomLevel = 1;
    snapZoom();
  });

  const btn3d = document.getElementById("toggle3D");
  if (btn3d) {
    btn3d.addEventListener("click", () => {
      const container = document.querySelector(".dungeon-container");
      if (!container) return;
      container.classList.toggle("flat-view");
      const isFlat = container.classList.contains("flat-view");
      btn3d.classList.toggle("active", !isFlat);
      btn3d.textContent = isFlat ? "⚠ Activer Vue 3D (Beta)" : "⚠ Désactiver Vue 3D";

      applyZoom();
    });
  }

  const grid = document.getElementById("grid");
  if (grid) {
    grid.addEventListener("click", (e) => {
      const cell = getCellFromEvent(e);
      if (!cell) return;
      const x = Number(cell.dataset.x);
      const y = Number(cell.dataset.y);
      if (Number.isNaN(x) || Number.isNaN(y)) return;
      if (state.mode === "place") sendAction(x, y, false);
      else sendAction(x, y, true);
    });

    grid.addEventListener("contextmenu", (e) => {
      const cell = getCellFromEvent(e);
      if (!cell) return;
      e.preventDefault();
      const x = Number(cell.dataset.x);
      const y = Number(cell.dataset.y);
      if (Number.isNaN(x) || Number.isNaN(y)) return;
      sendAction(x, y, true);
    });
  }
}

function getCellFromEvent(e) {
  const targetCell = e.target.closest?.(".cell");
  if (targetCell) return targetCell;
  const elements = document.elementsFromPoint(e.clientX, e.clientY);
  for (const el of elements) {
    if (el.classList?.contains("cell")) return el;
  }
  return null;
}

window.addEventListener("DOMContentLoaded", () => {
  bindEvents();
  loadDungeon();
  snapZoom();
});
