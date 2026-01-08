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
const ZOOM_MIN = 0.4;
const ZOOM_MAX = 3.0;

const ZOOM_STEP = 0.2;
const ZOOM_END_DELAY = 120;
let autoWaveTimer = 0;
let isPainting = false;
let paintMode = "place";
let lastPaintedId = "";
let suppressClick = false;
let hoveredCell = null;
let gamePaused = false;
let endgameShown = false;
const AUTO_SPEEDS = [1200, 800, 500];
const AUTO_SPEED_LABELS = ["x0.5", "x1", "x2"];
let autoSpeedIndex = 1;
let autoWaveInterval = AUTO_SPEEDS[autoSpeedIndex];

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
  const time = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });
  el.innerHTML = `<div style="margin-bottom:4px"><span style="color:#666">[${time}]</span> ${msg}</div>` + el.innerHTML;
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
    case "X":
    case "^":
      return "TrapTile";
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
  cell.style.zIndex = String(y);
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
    if (container) container.appendChild(buildHeroElement());
    return;
  }

  if (sym === "M") {
    cell.dataset.type = "FloorTile";
    if (container) container.appendChild(buildMonsterElement());
    return;
  }

  cell.dataset.type = getTileClassFromSymbol(sym);
}

function patchCell(x, y, sym) {
  setCharInDungeon(x, y, sym);
  const type = (sym === "H" || sym === "M") ? "FloorTile" : getTileClassFromSymbol(sym);
  updateSingleCellVisuals(x, y, type, sym);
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
    state.dungeon.entry = data.entry || null;
    state.dungeon.treasure = data.treasure || null;
    const grid = document.getElementById("grid");
    if (grid && grid.children.length === 0) {
      buildInitialGrid(data);
    } else {
      updateGridContent(data);
    }
    state.actionsSinceSync = 0;
    updateStatus(`Connecté • ${data.width}x${data.height}`);
    refreshStatus();
  } catch (e) {
    updateStatus("Erreur de connexion");
    showToast("Impossible de charger le donjon", "error");
    console.error(e);
  }
}

function renderGridFromCache() {
  const data = {
    width: state.dungeon.width,
    height: state.dungeon.height,
    rows: state.dungeon.rows
  };
  const grid = document.getElementById("grid");
  if (grid && grid.children.length === 0) buildInitialGrid(data);
  else updateGridContent(data);
}

function buildInitialGrid(data) {
  const grid = document.getElementById("grid");
  if (!grid) return;
  grid.innerHTML = "";
  grid.style.gridTemplateColumns = `repeat(${data.width}, var(--s))`;
  grid.style.gridTemplateRows = `repeat(${data.height}, var(--s))`;

  for (let y = 0; y < data.height; y++) {
    for (let x = 0; x < data.width; x++) {
      const cell = createCellElement(x, y);
      grid.appendChild(cell);
    }
  }
  updateGridContent(data);
}

function updateGridContent(data) {
  data.rows.forEach((rowStr, y) => {
    for (let x = 0; x < rowStr.length; x++) {
      const sym = rowStr[x];
      let type = getTileClassFromSymbol(sym);
      if (sym === "H" || sym === "M") type = "FloorTile";
      updateSingleCellVisuals(x, y, type, sym);
    }
  });
}

function updateSingleCell(x, y, type) {
  updateSingleCellVisuals(x, y, type, getSymbolFromClass(type));
}

function updateSingleCellVisuals(x, y, type, sym) {
  const cell = document.getElementById(`cell-${x}-${y}`);
  if (!cell) return;
  cell.dataset.type = type;
  const container = cell.querySelector(".occupant-container");
  if (container) container.innerHTML = "";
  if (sym === "H") {
    if (container) container.appendChild(buildHeroElement());
  } else if (sym === "M") {
    if (container) container.appendChild(buildMonsterElement());
  }
}

function buildHeroElement() {
  const hero = document.createElement("div");
  hero.className = "occupant-hero";

  const bb = document.createElement("div");
  bb.className = "hero-billboard";

  const p1 = document.createElement("div");
  p1.className = "hero-plane plane-a";

  const p2 = document.createElement("div");
  p2.className = "hero-plane plane-b";

  bb.appendChild(p1);
  bb.appendChild(p2);
  hero.appendChild(bb);
  return hero;
}

function buildMonsterElement() {
  const monster = document.createElement("div");
  monster.className = "occupant-monster";

  const bb = document.createElement("div");
  bb.className = "monster-billboard";

  const p1 = document.createElement("div");
  p1.className = "monster-plane plane-a";

  const p2 = document.createElement("div");
  p2.className = "monster-plane plane-b";

  bb.appendChild(p1);
  bb.appendChild(p2);
  monster.appendChild(bb);
  return monster;
}

function getSymbolFromClass(cls) {
  if (cls === "WallTile") return "#";
  if (cls === "TrapTile") return "X";
  if (cls === "EntryTile") return "E";
  if (cls === "TreasureTile") return "T";
  return ".";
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
  if (gamePaused) return;
  if (!isDelete && state.selectedTile === "Monster") {
    await sendMonster(x, y);
    return;
  }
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
    refreshStatus();
  } catch (e) {
    log("Erreur réseau");
    console.error(e);
  }
}

async function sendMonster(x, y) {
  if (gamePaused) return;
  const monsterType = document.getElementById("monsterType")?.value || "goblin";
  try {
    const res = await fetch("/api/monsters", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ x, y, monsterType })
    });
    const result = await res.json();
    if (!result.success) {
      log(`POST [${x},${y}] : ERREUR ${result.errorCode}`);
      showToast(result.message || "Action impossible", "error");
      return;
    }
    log(`POST [${x},${y}] : OK`);
    await loadDungeon();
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
  document.addEventListener("pointerdown", (e) => {
    if (e.button !== 0) return;
    const cell = getCellFromEvent(e);
    if (!cell) return;
    startPainting(cell, e.pointerId);
    e.preventDefault();
    e.stopPropagation();
  }, true);

  document.getElementById("modePlace")?.addEventListener("click", () => setMode("place"));
  document.getElementById("modeRemove")?.addEventListener("click", () => setMode("remove"));

  document.querySelectorAll(".btn-tile").forEach(btn => {
    btn.addEventListener("click", () => setSelectedTile(btn.dataset.tile));
  });

  document.getElementById("reload")?.addEventListener("click", loadDungeon);
  document.getElementById("resetGame")?.addEventListener("click", async () => {
    try {
      const res = await fetch("/api/reset", { method: "POST" });
      if (!res.ok) {
        const text = await res.text();
        showToast(`Erreur serveur (${res.status})`, "error");
        log(text.slice(0, 200));
        return;
      }
      const result = await res.json();
      if (!result.success) {
        showToast(result.message || "Action impossible", "error");
        return;
      }
      setAutoWave(false);
      endgameShown = false;
      gamePaused = false;
      hideEndgameOverlay();
      showToast(result.message, "success");
      await loadDungeon();
    } catch (e) {
      showToast("Erreur réseau", "error");
      console.error(e);
    }
  });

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

  document.getElementById("waveStart")?.addEventListener("click", async () => {
    try {
      const res = await fetch("/api/wave/start", { method: "POST" });
      const result = await res.json();
      if (!result.success) {
        showToast(result.message || "Action impossible", "error");
        return;
      }
      showToast(result.message, "success");
      await loadDungeon();
    } catch (e) {
      showToast("Erreur réseau", "error");
      console.error(e);
    }
  });

  document.getElementById("waveNext")?.addEventListener("click", async () => {
    await triggerWaveNext(false);
  });

  document.getElementById("waveAuto")?.addEventListener("click", () => {
    setAutoWave(autoWaveTimer === 0);
  });

  document.getElementById("waveSpeed")?.addEventListener("click", () => {
    setAutoWaveSpeed((autoSpeedIndex + 1) % AUTO_SPEEDS.length);
  });

  document.getElementById("endgameOverlay")?.addEventListener("click", () => {
    hideEndgameOverlay();
  });

  const btn3d = document.getElementById("toggle3D");
  if (btn3d) {
    btn3d.addEventListener("click", () => {
      const container = document.querySelector(".dungeon-container");
      if (!container) return;
      container.classList.toggle("flat-view");
      const isFlat = container.classList.contains("flat-view");
      btn3d.classList.toggle("active", !isFlat);
      btn3d.innerHTML = isFlat ? '<span class="icon">View</span> 3D' : '<span class="icon">View</span> 2D';

      applyZoom();
    });
  }

  const grid = document.getElementById("grid");
  if (grid) {
    grid.addEventListener("pointerdown", (e) => {
      if (e.button !== 0) return;
      const cell = getCellFromEvent(e);
      if (!cell) return;
      startPainting(cell, e.pointerId);
    });

    grid.addEventListener("pointermove", (e) => {
      if (!isPainting || (e.buttons & 1) === 0) return;
      const cell = getCellFromEvent(e);
      if (!cell) return;
      handleCellAction(cell, paintMode);
    });

    grid.addEventListener("pointerup", (e) => {
      if (!isPainting) return;
      isPainting = false;
      lastPaintedId = "";
      grid.releasePointerCapture?.(e.pointerId);
      setTimeout(() => { suppressClick = false; }, 0);
    });

    grid.addEventListener("pointerleave", () => {
      if (!isPainting) return;
      isPainting = false;
      lastPaintedId = "";
      setTimeout(() => { suppressClick = false; }, 0);
    });

    grid.addEventListener("pointerleave", () => {
      if (hoveredCell) hoveredCell.classList.remove("hovered");
      hoveredCell = null;
    });


    grid.addEventListener("click", (e) => {
      if (suppressClick) return;
      const cell = getCellFromEvent(e);
      if (!cell) return;
      handleCellAction(cell, state.mode);
    });

    grid.addEventListener("contextmenu", (e) => {
      const cell = getCellFromEvent(e);
      if (!cell) return;
      e.preventDefault();
      handleCellAction(cell, "remove");
    });
  }

  document.addEventListener("mousemove", (e) => {
    const cell = getCellFromEvent(e);
    if (cell === hoveredCell) return;
    if (hoveredCell) hoveredCell.classList.remove("hovered");
    hoveredCell = cell;
    if (hoveredCell) hoveredCell.classList.add("hovered");
  });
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

function startPainting(cell, pointerId) {
  if (isPainting) return;
  isPainting = true;
  paintMode = state.mode;
  lastPaintedId = "";
  suppressClick = true;
  const grid = document.getElementById("grid");
  grid?.setPointerCapture?.(pointerId);
  handleCellAction(cell, paintMode);
}

function handleCellAction(cell, mode) {
  if (gamePaused) return;
  const id = cell.id || `${cell.dataset.x}-${cell.dataset.y}`;
  if (id === lastPaintedId) return;
  lastPaintedId = id;
  const x = Number(cell.dataset.x);
  const y = Number(cell.dataset.y);
  if (Number.isNaN(x) || Number.isNaN(y)) return;
  if (mode === "place") sendAction(x, y, false);
  else sendAction(x, y, true);
}

window.addEventListener("DOMContentLoaded", () => {
  bindEvents();
  loadDungeon();
  snapZoom();
  setAutoWaveSpeed(autoSpeedIndex);
});

async function refreshStatus() {
  updateStatusPanel();
}

async function updateStatusPanel() {
  const budgetEl = document.getElementById("budgetValue");
  const waveEl = document.getElementById("waveStatus");
  const heroEl = document.getElementById("heroList");
  const monsterEl = document.getElementById("monsterList");
  if (!budgetEl || !waveEl || !heroEl || !monsterEl) return;
  try {
    const res = await fetch("/api/status");
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();
    budgetEl.textContent = String(data.budget);
    const empty = data.empty ? "Terminée" : "En cours";
    waveEl.textContent = `Niv ${data.level} (${data.waiting}) • ${empty}`;
    heroEl.textContent = formatActors(data.heroes);
    monsterEl.textContent = formatActors(data.monsters);
    checkTreasureCaptured(data.heroes);
    renderHeroes(data.heroes);
    renderMonsters(data.monsters);
  } catch (e) {
    budgetEl.textContent = "—";
    waveEl.textContent = "—";
    heroEl.textContent = "—";
    monsterEl.textContent = "—";
  }
}

function formatActors(list) {
  if (!Array.isArray(list) || list.length === 0) return "—";
  return list
    .map(actor => `${actor.type} [${actor.hp}hp] @ ${actor.x},${actor.y}`)
    .join("\n");
}

function renderHeroes(heroes) {
  const heroMap = new Map();
  if (Array.isArray(heroes)) {
    for (const hero of heroes) {
      heroMap.set(`${hero.x},${hero.y}`, hero.type);
    }
  }

  document.querySelectorAll(".occupant-hero").forEach(el => {
    const cell = el.closest(".cell");
    if (!cell) return;
    const key = `${cell.dataset.x},${cell.dataset.y}`;
    const type = heroMap.get(key);
    if (type) el.dataset.hero = type;
    else el.dataset.hero = "";
  });
}

function renderMonsters(monsters) {
  const monsterMap = new Map();
  if (Array.isArray(monsters)) {
    for (const monster of monsters) {
      monsterMap.set(`${monster.x},${monster.y}`, monster.type);
    }
  }

  document.querySelectorAll(".occupant-monster").forEach(el => {
    const cell = el.closest(".cell");
    if (!cell) return;
    const key = `${cell.dataset.x},${cell.dataset.y}`;
    const type = monsterMap.get(key);
    if (type) el.dataset.monster = type;
    else el.dataset.monster = "";
  });
}

function setAutoWave(enabled) {
  const btn = document.getElementById("waveAuto");
  if (!btn) return;
  if (enabled) {
    if (gamePaused) return;
    autoWaveTimer = window.setInterval(() => {
      triggerWaveNext(true);
    }, autoWaveInterval);
    btn.classList.add("active");
    btn.textContent = "Auto: ON";
    return;
  }
  if (autoWaveTimer) {
    clearInterval(autoWaveTimer);
    autoWaveTimer = 0;
  }
  btn.classList.remove("active");
  btn.textContent = "Auto: OFF";
}

function setAutoWaveSpeed(index) {
  autoSpeedIndex = index;
  autoWaveInterval = AUTO_SPEEDS[autoSpeedIndex];
  const btn = document.getElementById("waveSpeed");
  if (btn) btn.textContent = `Vitesse ${AUTO_SPEED_LABELS[autoSpeedIndex]}`;
  if (autoWaveTimer) {
    setAutoWave(false);
    setAutoWave(true);
  }
}

async function triggerWaveNext(silent) {
  if (gamePaused) return;
  try {
    const res = await fetch("/api/wave/next", { method: "POST" });
    const result = await res.json();
    if (!result.success) {
      if (!silent) showToast(result.message || "Action impossible", "error");
      return;
    }
    if (result.message && result.message.includes("VICTOIRE")) {
      showEndgameOverlay("TRÉSOR PILLÉ", "Les héros ont atteint la relique");
    }
    if (!silent) showToast(result.message, "info");
    await loadDungeon();
  } catch (e) {
    if (!silent) showToast("Erreur réseau", "error");
    console.error(e);
  }
}

function showEndgameOverlay(title, subtitle) {
  const overlay = document.getElementById("endgameOverlay");
  if (!overlay || endgameShown) return;
  const text = overlay.querySelector(".endgame-text");
  const sub = overlay.querySelector(".endgame-sub");
  if (text) text.textContent = title;
  if (sub) sub.textContent = subtitle;
  overlay.classList.add("show");
  endgameShown = true;
  gamePaused = true;
  setAutoWave(false);
}

function hideEndgameOverlay() {
  const overlay = document.getElementById("endgameOverlay");
  if (!overlay) return;
  overlay.classList.remove("show");
  gamePaused = false;
}

function checkTreasureCaptured(heroes) {
  if (!state.dungeon.treasure || endgameShown) return;
  const tx = state.dungeon.treasure.x;
  const ty = state.dungeon.treasure.y;
  if (typeof tx !== "number" || typeof ty !== "number") return;
  if (Array.isArray(heroes) && heroes.some(h => h.x === tx && h.y === ty)) {
    showEndgameOverlay("TRÉSOR PILLÉ", "Les héros ont atteint la relique");
  }
}
