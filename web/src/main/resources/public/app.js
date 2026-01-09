const state = {
  selectedTile: "FloorTile",
  mode: "place",
  isDragging: false,
  dungeon: { width: 0, height: 0, rows: [] },
  prevRows: [],
  lastHeroes: [],
  canEdit: true,
  waveEmpty: true,
  currentLevel: 0,
  treasureReached: false,
  lastWaveSummary: null,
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
let victoryShown = false;
let heroesEverPresent = false;
let lastHpMap = new Map();
let lastHeroPositions = new Map();
let combatVideoEnabled = true;
let combatVideoActive = false;
let lastDamageAt = 0;
let editMusic = null;
let waveMusic = null;
let audioUnlocked = false;
let musicVolume = 0.6;
let sfxVolume = 0.8;
let fightMusic = null;
let failMusic = null;
let winMusic = null;
let spikeMusic = null;
let trapPlaceMusic = null;
let wallPlaceMusic = null;
let portalPlaceMusic = null;
let goldPlaceMusic = null;
let nazgulPlaceMusic = null;
let urukhaiPlaceMusic = null;
let goblinPlaceMusic = null;
let lastEditLockToastAt = 0;
const AUTO_SPEEDS = [1200, 800, 500];
const AUTO_SPEED_LABELS = ["x0.5", "x1", "x2"];
let autoSpeedIndex = 1;
let autoWaveInterval = AUTO_SPEEDS[autoSpeedIndex];
const HERO_MAX_HP = { aragorn: 120, gandalf: 90, gimli: 170 };
const MONSTER_STATS = {
  goblin: { hp: 45, atk: 12, range: 1, cost: 35 },
  urukhai: { hp: 120, atk: 35, range: 1, cost: 120 },
  nazgul: { hp: 100, atk: 20, range: 2, cost: 1000 }
};

function normalizeToastMessage(message, type, fallback) {
  let text = typeof message === "string" ? message.trim() : "";
  if (!text && typeof fallback === "string") {
    text = fallback.trim();
  }
  if (!text) return "";
  if (text.startsWith("{") || text.includes("\"message\"")) {
    try {
      const parsed = JSON.parse(text);
      if (parsed && typeof parsed.message === "string") {
        text = parsed.message.trim();
      }
    } catch {
      const match = text.match(/"message"\s*:\s*"([^"]+)"/);
      if (match && match[1]) {
        text = match[1].trim();
      }
    }
  }
  if (type === "error") {
    text = text.replace(/\s*\(.*?\)\s*$/, "").trim();
  }
  if (text === "Action impossible") {
    return "Action impossible pour le moment.";
  }
  if (text === "Réponse invalide") {
    return "Réponse serveur invalide.";
  }
  if (text === "Erreur serveur") {
    return "Erreur serveur. Réessaie.";
  }
  if (text === "Erreur réseau") {
    return "Connexion perdue. Réessaie.";
  }
  return text;
}

function showToast(message, type = "info", fallback) {
  const container = document.getElementById("toast-container");
  if (!container) return;
  const text = normalizeToastMessage(message, type, fallback);
  if (!text) return;
  const toast = document.createElement("div");
  toast.className = `toast ${type}`;
  toast.textContent = text;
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
    const prevWidth = state.dungeon.width;
    const prevHeight = state.dungeon.height;
    state.prevRows = state.dungeon.rows.slice();
    state.dungeon.width = data.width;
    state.dungeon.height = data.height;
    state.dungeon.rows = Array.isArray(data.rows) ? data.rows.slice() : [];
    state.dungeon.entry = data.entry || null;
    state.dungeon.treasure = data.treasure || null;
    const grid = document.getElementById("grid");
    const sizeChanged = prevWidth !== data.width || prevHeight !== data.height;
    if (grid && (grid.children.length === 0 || sizeChanged)) {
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
  const hp = document.createElement("div");
  hp.className = "hp-bar";
  const hpFill = document.createElement("div");
  hpFill.className = "hp-fill";
  hp.appendChild(hpFill);
  hero.appendChild(hp);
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
  const hp = document.createElement("div");
  hp.className = "hp-bar";
  const hpFill = document.createElement("div");
  hpFill.className = "hp-fill";
  hp.appendChild(hpFill);
  monster.appendChild(hp);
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
  if (!state.canEdit) {
    showEditLocked();
    return;
  }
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
    if (!isDelete) playPlaceSound(state.selectedTile);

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
  if (!state.canEdit) {
    showEditLocked();
    return;
  }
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
    playMonsterPlaceSound(monsterType);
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
  if (container.classList.contains("flat-view")) {
    const size = TILE_BASE * zoomLevel;
    container.style.setProperty("--s", `${size}px`);
    container.style.setProperty("--h", `${size}px`);
    container.style.setProperty("--zoom", "1");
    return;
  }
  const scale = zoomLevel / baseZoom;
  container.style.setProperty("--zoom", String(scale));
}

function bindEvents() {
  document.querySelectorAll(".hud-top, .hud-right, .hud-bottom").forEach(el => {
    el.addEventListener("pointerdown", (e) => {
      e.stopPropagation();
    }, true);
  });
  document.getElementById("settingsPanel")?.addEventListener("pointerdown", (e) => {
    e.stopPropagation();
  }, true);

  document.addEventListener("pointerdown", (e) => {
    if (e.target.closest(".hud-top, .hud-right, .hud-bottom, .settings-panel")) return;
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
    btn.addEventListener("click", () => {
      if (!btn.dataset.tile) return;
      setSelectedTile(btn.dataset.tile);
    });
  });
  document.getElementById("monsterType")?.addEventListener("change", updateMonsterStatsUI);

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
      victoryShown = false;
      heroesEverPresent = false;
      lastHpMap = new Map();
      lastHeroPositions = new Map();
      state.treasureReached = false;
      gamePaused = false;
      hideOverlays();
      stopCombatVideo();
      stopFightMusic();
      if (winMusic) winMusic.pause();
      if (failMusic) failMusic.pause();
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

  document.getElementById("expandDungeon")?.addEventListener("click", async () => {
    try {
      const res = await fetch("/api/dungeon/expand", { method: "POST" });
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

  document.getElementById("saveGame")?.addEventListener("click", async () => {
    const input = document.getElementById("saveName");
    const name = input?.value.trim() || "";
    if (!name) {
      showToast("Nom de sauvegarde requis", "error");
      return;
    }
    try {
      const res = await fetch("/api/save", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name })
      });
      const result = await res.json();
      if (!result.success) {
        showToast(result.message || "Sauvegarde impossible", "error");
        return;
      }
      showToast(result.message || "Sauvegarde créée", "success");
      await loadSaveList();
    } catch (e) {
      showToast("Erreur réseau", "error");
      console.error(e);
    }
  });

  document.getElementById("loadGame")?.addEventListener("click", async () => {
    const input = document.getElementById("saveName");
    const list = document.getElementById("saveList");
    const name = list?.value || input?.value.trim() || "";
    if (!state.canEdit) {
      showToast("Impossible de charger pendant une vague", "error");
      return;
    }
    if (!name) {
      showToast("Nom de sauvegarde requis", "error");
      return;
    }
    try {
      const res = await fetch("/api/load", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name })
      });
      const result = await res.json();
      if (!result.success) {
        showToast(result.message || "Chargement impossible", "error");
        return;
      }
      showToast(result.message || "Sauvegarde chargée", "success");
      heroesEverPresent = false;
      lastHpMap = new Map();
      lastHeroPositions = new Map();
      hideOverlays();
      victoryShown = false;
      endgameShown = false;
      gamePaused = false;
      stopCombatVideo();
      playDoorAnimation();
      await loadDungeon();
      await loadSaveList();
    } catch (e) {
      showToast("Erreur réseau", "error");
      console.error(e);
    }
  });

  document.getElementById("waveStart")?.addEventListener("click", async () => {
    try {
      const res = await fetch("/api/wave/start", { method: "POST" });
      const result = await res.json();
      if (!result.success) {
        showToast(result.message || "Action impossible", "error");
        return;
      }
      if (waveMusic) {
        if (editMusic) editMusic.pause();
        waveMusic.currentTime = 0;
        if (audioUnlocked) waveMusic.muted = false;
        waveMusic.play().catch(() => {});
        waveMusic.onended = () => {
          if (editMusic) editMusic.play().catch(() => {});
        };
      }
      victoryShown = false;
      endgameShown = false;
      heroesEverPresent = false;
      lastHpMap = new Map();
      lastHeroPositions = new Map();
      state.waveEmpty = false;
      showWaveBanner("Vague lancée");
      showToast(result.message, "success");
      await loadDungeon();
    } catch (e) {
      showToast("Erreur réseau", "error");
      console.error(e);
    }
  });

  document.getElementById("waveNext")?.addEventListener("click", async () => {
    showWaveBanner("Tour suivant");
    await triggerWaveNext(false);
  });

  document.getElementById("waveAbort")?.addEventListener("click", async () => {
    try {
      const res = await fetch("/api/wave/abort", { method: "POST" });
      const result = await res.json();
      if (!result.success) {
        showToast(result.message || "Action impossible", "error");
        return;
      }
      showToast(result.message, "success");
      endgameShown = false;
      victoryShown = false;
      showEndgameOverlay("ABANDON", "La vague a été abandonnée");
      stopCombatVideo();
      stopFightMusic();
      if (waveMusic) waveMusic.pause();
      if (editMusic) editMusic.play().catch(() => {});
      await loadDungeon();
    } catch (e) {
      showToast("Erreur réseau", "error");
      console.error(e);
    }
  });

  document.getElementById("waveAuto")?.addEventListener("click", () => {
    setAutoWave(autoWaveTimer === 0);
  });

  document.getElementById("waveSpeed")?.addEventListener("click", () => {
    setAutoWaveSpeed((autoSpeedIndex + 1) % AUTO_SPEEDS.length);
  });

  document.getElementById("heroStrategy")?.addEventListener("change", async (e) => {
    const value = e.target.value;
    try {
      const res = await fetch("/api/strategy", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name: value })
      });
      const result = await res.json();
      if (!result.success) {
        showToast(result.message || "Action impossible", "error");
        await loadStrategy();
        return;
      }
      showToast(result.message, "success");
    } catch (err) {
      showToast("Erreur réseau", "error");
      console.error(err);
    }
  });

  document.getElementById("endgameOverlay")?.addEventListener("click", () => hideOverlays());
  document.getElementById("victoryOverlay")?.addEventListener("click", () => hideOverlays());
  const secretTrigger = document.getElementById("secretTrigger");
  const secretOverlay = document.getElementById("secretOverlay");
  const secretVideo = document.getElementById("secretVideo");
  editMusic = document.getElementById("editMusic");
  waveMusic = document.getElementById("waveMusic");
  fightMusic = document.getElementById("fightMusic");
  failMusic = document.getElementById("failMusic");
  winMusic = document.getElementById("winMusic");
  spikeMusic = document.getElementById("spikeMusic");
  trapPlaceMusic = document.getElementById("trapPlaceMusic");
  wallPlaceMusic = document.getElementById("wallPlaceMusic");
  portalPlaceMusic = document.getElementById("portalPlaceMusic");
  goldPlaceMusic = document.getElementById("goldPlaceMusic");
  nazgulPlaceMusic = document.getElementById("nazgulPlaceMusic");
  urukhaiPlaceMusic = document.getElementById("urukhaiPlaceMusic");
  goblinPlaceMusic = document.getElementById("goblinPlaceMusic");
  const combatToggle = document.getElementById("combatVideoToggle");
  const settingsPanel = document.getElementById("settingsPanel");
  const openSettings = document.getElementById("openSettings");
  const closeSettings = document.getElementById("closeSettings");
  const musicSlider = document.getElementById("musicVolume");
  const sfxSlider = document.getElementById("sfxVolume");
  const musicValue = document.getElementById("musicValue");
  const sfxValue = document.getElementById("sfxValue");
  if (secretTrigger && secretOverlay && secretVideo) {
    secretTrigger.addEventListener("click", () => {
      secretOverlay.classList.add("show");
      secretOverlay.setAttribute("aria-hidden", "false");
      secretVideo.currentTime = 0;
      secretVideo.play();
    });
    secretOverlay.addEventListener("click", () => {
      secretOverlay.classList.remove("show");
      secretOverlay.setAttribute("aria-hidden", "true");
      secretVideo.pause();
    });
  }
  if (combatToggle) {
    combatToggle.addEventListener("change", () => {
      combatVideoEnabled = combatToggle.checked;
      if (!combatVideoEnabled) stopCombatVideo();
    });
  }
  if (openSettings && settingsPanel) {
    openSettings.addEventListener("click", () => {
      settingsPanel.classList.add("show");
      settingsPanel.setAttribute("aria-hidden", "false");
    });
  }
  if (closeSettings && settingsPanel) {
    closeSettings.addEventListener("click", () => {
      settingsPanel.classList.remove("show");
      settingsPanel.setAttribute("aria-hidden", "true");
    });
  }
  if (settingsPanel) {
    settingsPanel.addEventListener("click", (e) => {
      if (e.target === settingsPanel) {
        settingsPanel.classList.remove("show");
        settingsPanel.setAttribute("aria-hidden", "true");
      }
    });
  }
  if (musicSlider) {
    musicSlider.value = String(Math.round(musicVolume * 100));
    if (musicValue) musicValue.textContent = `${musicSlider.value}%`;
    musicSlider.addEventListener("input", () => {
      musicVolume = Number(musicSlider.value) / 100;
      if (musicValue) musicValue.textContent = `${musicSlider.value}%`;
      applyAudioVolumes();
    });
  }
  if (sfxSlider) {
    sfxSlider.value = String(Math.round(sfxVolume * 100));
    if (sfxValue) sfxValue.textContent = `${sfxSlider.value}%`;
    sfxSlider.addEventListener("input", () => {
      sfxVolume = Number(sfxSlider.value) / 100;
      if (sfxValue) sfxValue.textContent = `${sfxSlider.value}%`;
      applyAudioVolumes();
    });
  }
  applyAudioVolumes();

  if (editMusic) {
    editMusic.muted = true;
    editMusic.volume = musicVolume;
    editMusic.play().catch(() => {});
  }
  if (waveMusic) {
    waveMusic.muted = true;
    waveMusic.volume = musicVolume;
  }
  if (fightMusic) {
    fightMusic.muted = true;
    fightMusic.volume = sfxVolume;
  }
  if (failMusic) {
    failMusic.muted = true;
    failMusic.volume = sfxVolume;
  }
  if (winMusic) {
    winMusic.muted = true;
    winMusic.volume = sfxVolume;
  }
  if (spikeMusic) {
    spikeMusic.muted = true;
    spikeMusic.volume = sfxVolume;
  }
  if (trapPlaceMusic) {
    trapPlaceMusic.muted = true;
    trapPlaceMusic.volume = sfxVolume;
  }
  if (wallPlaceMusic) {
    wallPlaceMusic.muted = true;
    wallPlaceMusic.volume = sfxVolume;
  }
  if (portalPlaceMusic) {
    portalPlaceMusic.muted = true;
    portalPlaceMusic.volume = sfxVolume;
  }
  if (goldPlaceMusic) {
    goldPlaceMusic.muted = true;
    goldPlaceMusic.volume = sfxVolume;
  }
  if (nazgulPlaceMusic) {
    nazgulPlaceMusic.muted = true;
    nazgulPlaceMusic.volume = sfxVolume;
  }
  if (urukhaiPlaceMusic) {
    urukhaiPlaceMusic.muted = true;
    urukhaiPlaceMusic.volume = sfxVolume;
  }
  if (goblinPlaceMusic) {
    goblinPlaceMusic.muted = true;
    goblinPlaceMusic.volume = sfxVolume;
  }
  if (secretVideo) secretVideo.volume = sfxVolume;
  const unlockAudio = () => {
    audioUnlocked = true;
    if (editMusic) {
      editMusic.muted = false;
      editMusic.volume = musicVolume;
      editMusic.play().catch(() => {});
    }
    if (waveMusic) {
      waveMusic.muted = false;
      waveMusic.volume = musicVolume;
    }
    if (fightMusic) {
      fightMusic.muted = false;
      fightMusic.volume = sfxVolume;
    }
    if (failMusic) {
      failMusic.muted = false;
      failMusic.volume = sfxVolume;
    }
    if (winMusic) {
      winMusic.muted = false;
      winMusic.volume = sfxVolume;
    }
    if (spikeMusic) {
      spikeMusic.muted = false;
      spikeMusic.volume = sfxVolume;
    }
    if (trapPlaceMusic) {
      trapPlaceMusic.muted = false;
      trapPlaceMusic.volume = sfxVolume;
    }
    if (wallPlaceMusic) {
      wallPlaceMusic.muted = false;
      wallPlaceMusic.volume = sfxVolume;
    }
    if (portalPlaceMusic) {
      portalPlaceMusic.muted = false;
      portalPlaceMusic.volume = sfxVolume;
    }
    if (goldPlaceMusic) {
      goldPlaceMusic.muted = false;
      goldPlaceMusic.volume = sfxVolume;
    }
    if (nazgulPlaceMusic) {
      nazgulPlaceMusic.muted = false;
      nazgulPlaceMusic.volume = sfxVolume;
    }
    if (urukhaiPlaceMusic) {
      urukhaiPlaceMusic.muted = false;
      urukhaiPlaceMusic.volume = sfxVolume;
    }
    if (goblinPlaceMusic) {
      goblinPlaceMusic.muted = false;
      goblinPlaceMusic.volume = sfxVolume;
    }
    if (secretVideo) secretVideo.volume = sfxVolume;
    window.removeEventListener("pointerdown", unlockAudio);
  };
  window.addEventListener("pointerdown", unlockAudio, { once: true });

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
  if (!state.canEdit) {
    showEditLocked();
    return;
  }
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
  loadSaveList();
  loadStrategy();
  snapZoom();
  setAutoWaveSpeed(autoSpeedIndex);
  updateMonsterStatsUI();
  connectSSE(); // Connexion Server-Sent Events pour les notifications en temps réel
});

let eventPollingInterval = null;

function connectSSE() {
  // Utiliser un polling léger optimisé au lieu de SSE pur
  // (plus compatible avec SparkJava)
  if (eventPollingInterval) {
    clearInterval(eventPollingInterval);
  }
  
  async function pollEvents() {
    try {
      const res = await fetch("/api/events/poll");
      if (!res.ok) return;
      const data = await res.json();
      
      if (data.type === "none") {
        return; // Pas d'événement
      }
      
      switch (data.type) {
        case "wave_started":
          console.log("Wave started event");
          refreshStatus();
          break;
        case "wave_ended":
          console.log("Wave ended event", data);
          refreshStatus();
          if (data.score !== undefined) {
            showToast(`Score de vague: ${data.score}`, "success");
          }
          break;
        case "turn_played":
          // Rafraîchir le statut après chaque tour
          refreshStatus();
          break;
        case "game_state_changed":
          console.log("Game state changed event");
          refreshStatus();
          loadDungeon(); // Recharger le donjon complet
          break;
      }
    } catch (e) {
      console.error("Event polling error", e);
    }
  }
  
  // Polling toutes les 500ms (plus efficace que le polling précédent de 2s)
  eventPollingInterval = setInterval(pollEvents, 500);
  pollEvents(); // Premier appel immédiat
}

async function refreshStatus() {
  updateStatusPanel();
}

async function updateStatusPanel() {
  const budgetEl = document.getElementById("budgetValue");
  const waveEl = document.getElementById("waveStatus");
  const heroEl = document.getElementById("heroList");
  const monsterEl = document.getElementById("monsterList");
  const waveScoreEl = document.getElementById("waveScore");
  const totalScoreEl = document.getElementById("totalScore");
  if (!budgetEl || !waveEl || !heroEl || !monsterEl) return;
  const wasEmpty = !!state.waveEmpty;
  try {
    const res = await fetch("/api/status");
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();
    budgetEl.textContent = String(data.budget);
    const isEmpty = !!data.empty;
    const empty = isEmpty ? "Terminée" : "En cours";
    waveEl.textContent = `Niv ${data.level} (${data.waiting}) • ${empty}`;
    heroEl.innerHTML = formatActors(data.heroes, "hero");
    monsterEl.innerHTML = formatActors(data.monsters, "monster");
    state.treasureReached = !!data.treasureReached;
    const currentLevel = Number.isFinite(data.level) ? data.level : state.currentLevel;
    state.currentLevel = currentLevel;
    const lastScore = Number.isFinite(data.lastScore) ? data.lastScore : 0;
    const totalScore = Number.isFinite(data.totalScore) ? data.totalScore : lastScore;
    const lastHeroesKilled = Number.isFinite(data.lastHeroesKilled) ? data.lastHeroesKilled : 0;
    const lastBudgetBonus = Number.isFinite(data.lastBudgetBonus)
      ? data.lastBudgetBonus
      : Math.max(0, (int) (lastScore*0.7));
    state.lastWaveSummary = {
      score: lastScore,
      totalScore,
      heroesKilled: lastHeroesKilled,
      budgetBonus: lastBudgetBonus
    };
    const liveScore = Number.isFinite(data.currentScore) ? data.currentScore : (data.lastScore ?? 0);
    if (waveScoreEl) waveScoreEl.textContent = String(liveScore);
    if (totalScoreEl) totalScoreEl.textContent = String(totalScore);
    updateEditLockState(data.editing !== false);
    if (!wasEmpty && isEmpty) {
      showWaveBanner(`Score vague: ${lastScore} • Total: ${totalScore}`);
      showToast(`Score de vague: ${lastScore}`, "success");
      if (state.treasureReached && !endgameShown) {
        showEndgameOverlay("TRÉSOR PILLÉ", "Les héros ont atteint la relique");
      }
    }
    state.waveEmpty = isEmpty;
    state.lastHeroes = Array.isArray(data.heroes) ? data.heroes.slice() : [];
    if (data.empty && editMusic) {
      if (waveMusic && !waveMusic.paused) waveMusic.pause();
      editMusic.play().catch(() => {});
    }
    checkTreasureCaptured(data.heroes);
    renderHeroes(data.heroes, data.monsters);
    renderMonsters(data.monsters);
    updateDamageEffects(data.heroes, data.monsters);
    detectTrapTriggers(data.heroes);
    checkHeroesDefeated(data.heroes);
  } catch (e) {
    budgetEl.textContent = "—";
    waveEl.textContent = "—";
    heroEl.innerHTML = formatActors([], "hero");
    monsterEl.innerHTML = formatActors([], "monster");
    if (waveScoreEl) waveScoreEl.textContent = "—";
    if (totalScoreEl) totalScoreEl.textContent = "—";
  }
}

async function loadSaveList() {
  const list = document.getElementById("saveList");
  if (!list) return;
  try {
    const res = await fetch("/api/saves");
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const saves = await res.json();
    list.innerHTML = "";
    if (Array.isArray(saves) && saves.length > 0) {
      for (const name of saves) {
        const opt = document.createElement("option");
        opt.value = name;
        opt.textContent = name;
        list.appendChild(opt);
      }
    } else {
      const opt = document.createElement("option");
      opt.value = "";
      opt.textContent = "Aucune sauvegarde";
      list.appendChild(opt);
    }
  } catch (e) {
    list.innerHTML = "";
    const opt = document.createElement("option");
    opt.value = "";
    opt.textContent = "Erreur de chargement";
    list.appendChild(opt);
  }
}

function updateEditLockState(canEdit) {
  state.canEdit = !!canEdit;
  document.body.classList.toggle("editing-locked", !state.canEdit);
  const controls = document.querySelectorAll(
    ".btn-tile, #modePlace, #modeRemove, #monsterType, #monsterPreview, #expandDungeon"
  );
  controls.forEach(el => {
    if ("disabled" in el) el.disabled = !state.canEdit;
  });
  const waveAbort = document.getElementById("waveAbort");
  if (waveAbort) waveAbort.disabled = state.canEdit;
  const strategySelect = document.getElementById("heroStrategy");
  if (strategySelect) strategySelect.disabled = !state.canEdit;
  if (state.canEdit && autoWaveTimer) {
    setAutoWave(false);
  }
}

function showEditLocked() {
  const now = Date.now();
  if (now - lastEditLockToastAt < 1200) return;
  lastEditLockToastAt = now;
  showToast("Impossible de modifier pendant une vague", "error");
}

function playDoorAnimation() {
  const overlay = document.getElementById("doorOverlay");
  if (!overlay) return;
  overlay.classList.add("open");
  overlay.setAttribute("aria-hidden", "false");
  const doorSound = document.getElementById("doorSound");
  if (doorSound) {
    doorSound.currentTime = 0;
    doorSound.play().catch(() => {});
  }
  window.setTimeout(() => {
    overlay.classList.remove("open");
    overlay.setAttribute("aria-hidden", "true");
  }, 1800);
}

function ensureEditingMode() {
  if (state.canEdit) return;
  fetch("/api/wave/abort", { method: "POST" })
    .then(() => loadDungeon())
    .catch(() => {});
}

async function loadStrategy() {
  const select = document.getElementById("heroStrategy");
  if (!select) return;
  try {
    const res = await fetch("/api/strategy");
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();
    if (data && data.name) {
      select.value = data.name;
    }
  } catch (e) {
    console.error(e);
  }
}

function formatActors(list, kind) {
  if (!Array.isArray(list) || list.length === 0) {
    return `<div class="roster-empty">—</div>`;
  }
  return list
    .map(actor => {
      const maxHp = kind === "hero"
        ? (HERO_MAX_HP[actor.type] || 100)
        : (MONSTER_STATS[actor.type]?.hp || 100);
      const pct = Math.max(0, Math.min(100, Math.round((actor.hp / maxHp) * 100)));
      return `
        <div class="roster-item" data-type="${actor.type}">
          <div class="roster-icon"></div>
          <div class="roster-info">
            <div class="roster-name">${actor.type}</div>
            <div class="roster-hp">
              <div class="roster-hp-fill" style="width:${pct}%"></div>
            </div>
          </div>
          <div class="roster-meta">${actor.hp}hp</div>
        </div>
      `;
    })
    .join("");
}

function renderHeroes(heroes, monsters) {
  const monsterPositions = new Set();
  const monsterList = Array.isArray(monsters) ? monsters : [];
  if (Array.isArray(monsters)) {
    for (const monster of monsters) {
      monsterPositions.add(`${monster.x},${monster.y}`);
    }
  }

  document.querySelectorAll(".cell[data-combat]")?.forEach(cell => {
    cell.removeAttribute("data-combat");
  });

  const heroList = Array.isArray(heroes) ? heroes : [];
  const displayHeroes = new Map();
  let hasCombat = false;

  for (const hero of heroList) {
    const posKey = `${hero.x},${hero.y}`;
    let displayKey = posKey;
    if (monsterPositions.has(posKey)) {
      const prev = lastHeroPositions.get(hero.type);
      if (prev) displayKey = `${prev.x},${prev.y}`;
      const combatCell = document.getElementById(`cell-${hero.x}-${hero.y}`);
      if (combatCell) combatCell.dataset.combat = "true";
      hasCombat = true;
    } else {
      for (const monster of monsterList) {
        const range = MONSTER_STATS[monster.type]?.range ?? 1;
        const dist = Math.abs(hero.x - monster.x) + Math.abs(hero.y - monster.y);
        if (dist <= range) {
          const combatCell = document.getElementById(`cell-${hero.x}-${hero.y}`);
          if (combatCell) combatCell.dataset.combat = "true";
          hasCombat = true;
          break;
        }
      }
    }
    displayHeroes.set(displayKey, hero);
    lastHeroPositions.set(hero.type, { x: hero.x, y: hero.y });
  }

  document.querySelectorAll(".occupant-hero").forEach(el => el.remove());

  for (const [posKey, hero] of displayHeroes) {
    const [x, y] = posKey.split(",").map(Number);
    const cell = document.getElementById(`cell-${x}-${y}`);
    if (!cell) continue;
    const container = cell.querySelector(".occupant-container");
    if (!container) continue;
    const el = buildHeroElement();
    el.dataset.hero = hero.type;
    const maxHp = HERO_MAX_HP[hero.type] || 100;
    const pct = Math.max(0, Math.min(100, Math.round((hero.hp / maxHp) * 100)));
    el.style.setProperty("--hp", `${pct}%`);
    container.appendChild(el);
  }

  updateCombatState(hasCombat);
}

function renderMonsters(monsters) {
  const monsterList = Array.isArray(monsters) ? monsters : [];
  document.querySelectorAll(".occupant-monster").forEach(el => el.remove());

  for (const monster of monsterList) {
    const cell = document.getElementById(`cell-${monster.x}-${monster.y}`);
    if (!cell) continue;
    const container = cell.querySelector(".occupant-container");
    if (!container) continue;
    const el = buildMonsterElement();
    el.dataset.monster = monster.type;
    const maxHp = MONSTER_STATS[monster.type]?.hp || 100;
    const pct = Math.max(0, Math.min(100, Math.round((monster.hp / maxHp) * 100)));
    el.style.setProperty("--hp", `${pct}%`);
    container.appendChild(el);
  }
}

function updateCombatState(active) {
  const recentDamage = Date.now() - lastDamageAt < 1200;
  if (!state.canEdit && (active || recentDamage)) {
    if (combatVideoEnabled) playCombatVideo();
    playFightMusic();
  } else {
    stopCombatVideo();
    stopFightMusic();
  }
}

function playCombatVideo() {
  if (combatVideoActive) return;
  const secretOverlay = document.getElementById("secretOverlay");
  const secretVideo = document.getElementById("secretVideo");
  if (!secretOverlay || !secretVideo) return;
  combatVideoActive = true;
  secretOverlay.classList.add("show");
  secretOverlay.setAttribute("aria-hidden", "false");
  secretVideo.currentTime = 0;
  secretVideo.volume = sfxVolume;
  secretVideo.muted = false;
  secretVideo.play();
}

function stopCombatVideo() {
  if (!combatVideoActive) return;
  const secretOverlay = document.getElementById("secretOverlay");
  const secretVideo = document.getElementById("secretVideo");
  if (secretVideo) secretVideo.pause();
  if (secretOverlay) {
    secretOverlay.classList.remove("show");
    secretOverlay.setAttribute("aria-hidden", "true");
  }
  combatVideoActive = false;
}

function playFightMusic() {
  if (!fightMusic) return;
  if (audioUnlocked) fightMusic.muted = false;
  fightMusic.volume = sfxVolume;
  if (fightMusic.paused) {
    fightMusic.currentTime = 0;
    fightMusic.play().catch(() => {});
  }
}

function stopFightMusic() {
  if (!fightMusic) return;
  fightMusic.pause();
  fightMusic.currentTime = 0;
}

function playPlaceSound(tileType) {
  const soundMap = {
    TrapTile: trapPlaceMusic,
    WallTile: wallPlaceMusic,
    EntryTile: portalPlaceMusic,
    TreasureTile: goldPlaceMusic
  };
  const sound = soundMap[tileType];
  if (!sound) return;
  if (audioUnlocked) sound.muted = false;
  sound.currentTime = 0;
  sound.volume = sfxVolume;
  sound.play().catch(() => {});
}

function playMonsterPlaceSound(monsterType) {
  const soundMap = {
    goblin: goblinPlaceMusic,
    urukhai: urukhaiPlaceMusic,
    nazgul: nazgulPlaceMusic
  };
  const sound = soundMap[monsterType];
  if (!sound) return;
  if (audioUnlocked) sound.muted = false;
  sound.currentTime = 0;
  sound.volume = sfxVolume;
  sound.play().catch(() => {});
}

function applyAudioVolumes() {
  if (editMusic) editMusic.volume = musicVolume;
  if (waveMusic) waveMusic.volume = musicVolume;
  const secretVideo = document.getElementById("secretVideo");
  if (secretVideo) secretVideo.volume = sfxVolume;
  if (fightMusic) fightMusic.volume = sfxVolume;
  if (failMusic) failMusic.volume = sfxVolume;
  if (winMusic) winMusic.volume = sfxVolume;
  if (spikeMusic) spikeMusic.volume = sfxVolume;
  if (trapPlaceMusic) trapPlaceMusic.volume = sfxVolume;
  if (wallPlaceMusic) wallPlaceMusic.volume = sfxVolume;
  if (portalPlaceMusic) portalPlaceMusic.volume = sfxVolume;
  if (goldPlaceMusic) goldPlaceMusic.volume = sfxVolume;
  if (nazgulPlaceMusic) nazgulPlaceMusic.volume = sfxVolume;
  if (urukhaiPlaceMusic) urukhaiPlaceMusic.volume = sfxVolume;
  if (goblinPlaceMusic) goblinPlaceMusic.volume = sfxVolume;
}

function updateDamageEffects(heroes, monsters) {
  const current = new Map();
  let damageDetected = false;
  const applyActors = (actors, kind) => {
    if (!Array.isArray(actors)) return;
    actors.forEach((actor, index) => {
      const key = `${kind}:${actor.type}:${index}`;
      current.set(key, actor.hp);
      const prev = lastHpMap.get(key);
      if (typeof prev === "number" && actor.hp < prev) {
        spawnDamage(actor.x, actor.y, prev - actor.hp, kind);
        damageDetected = true;
      }
    });
  };
  applyActors(heroes, "hero");
  applyActors(monsters, "monster");
  lastHpMap = current;
  if (damageDetected) {
    lastDamageAt = Date.now();
  }
}

function spawnDamage(x, y, amount, kind) {
  const cell = document.getElementById(`cell-${x}-${y}`);
  if (!cell) return;
  const dmg = document.createElement("div");
  dmg.className = `damage-float ${kind}`;
  dmg.textContent = `-${amount}`;
  cell.appendChild(dmg);
  setTimeout(() => dmg.remove(), 900);
}

function updateMonsterStatsUI() {
  const type = document.getElementById("monsterType")?.value || "goblin";
  const stats = MONSTER_STATS[type] || { hp: "—", atk: "—", range: "—", cost: "—" };
  const hpEl = document.getElementById("monsterHp");
  const atkEl = document.getElementById("monsterAtk");
  const rangeEl = document.getElementById("monsterRange");
  const costEl = document.getElementById("monsterCost");
  const previewEl = document.getElementById("monsterPreview");
  if (hpEl) hpEl.textContent = stats.hp;
  if (atkEl) atkEl.textContent = stats.atk;
  if (rangeEl) rangeEl.textContent = stats.range;
  if (costEl) costEl.textContent = stats.cost === "—" ? "—" : `${stats.cost}g`;
  if (previewEl) previewEl.dataset.monster = type;
}

function checkHeroesDefeated(heroes) {
  if (endgameShown || victoryShown) return;
  if (state.treasureReached) return;
  if (Array.isArray(heroes) && heroes.length > 0) heroesEverPresent = true;
  if (heroesEverPresent && Array.isArray(heroes) && heroes.length === 0) {
    showVictoryOverlay("VICTOIRE", "Tous les héros sont tombés");
  }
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
    const contentType = res.headers.get("content-type") || "";
    if (!res.ok) {
      const text = await res.text();
      if (!silent) showToast(text || "Erreur serveur", "error");
      return;
    }
    if (!contentType.includes("application/json")) {
      const text = await res.text();
      if (!silent) showToast(text || "Réponse invalide", "error");
      return;
    }
    const result = await res.json();
    if (!result.success) {
      if (!silent) showToast(result.message || "Action impossible", "error");
      return;
    }
    if (result.message) {
      const upper = result.message.toUpperCase();
      if (upper.includes("TRESOR") || upper.includes("TRÉSOR") || upper.includes("PILL")) {
        showEndgameOverlay("TRÉSOR PILLÉ", "Les héros ont atteint la relique");
      } else if ((upper.includes("HERO") || upper.includes("HÉRO")) && upper.includes("TOMB")) {
        showVictoryOverlay("VICTOIRE", "Tous les héros sont tombés");
      }
    }
    if (!silent) showToast(result.message, "info");
    await loadDungeon();
  } catch (e) {
    if (!silent) showToast("Erreur réseau", "error");
    console.error(e);
  }
}

function updateEndgameRecap(overlayId) {
  const summary = state.lastWaveSummary || {};
  const score = Number.isFinite(summary.score) ? summary.score : null;
  const total = Number.isFinite(summary.totalScore) ? summary.totalScore : null;
  const killed = Number.isFinite(summary.heroesKilled) ? summary.heroesKilled : null;
  const bonus = Number.isFinite(summary.budgetBonus) ? summary.budgetBonus : null;
  const overlay = document.getElementById(overlayId);
  if (!overlay) return;
  const scoreEl = overlay.querySelector("[data-recap='score']");
  const totalEl = overlay.querySelector("[data-recap='total']");
  const killedEl = overlay.querySelector("[data-recap='killed']");
  const bonusEl = overlay.querySelector("[data-recap='bonus']");
  if (scoreEl) scoreEl.textContent = score === null ? "—" : String(score);
  if (totalEl) totalEl.textContent = total === null ? "—" : String(total);
  if (killedEl) killedEl.textContent = killed === null ? "—" : String(killed);
  if (bonusEl) bonusEl.textContent = bonus === null ? "—" : String(bonus);
}

function showEndgameOverlay(title, subtitle) {
  if (endgameShown) return;
  updateEndgameRecap("endgameOverlay");
  showOverlay("endgameOverlay", title, subtitle);
  endgameShown = true;
  playFailSound();
  if (waveMusic) waveMusic.pause();
  stopFightMusic();
  if (editMusic) editMusic.play().catch(() => {});
  ensureEditingMode();
}

function showVictoryOverlay(title, subtitle) {
  if (victoryShown) return;
  updateEndgameRecap("victoryOverlay");
  showOverlay("victoryOverlay", title, subtitle);
  victoryShown = true;
  playWinSound();
  if (waveMusic) waveMusic.pause();
  stopFightMusic();
  if (editMusic) editMusic.play().catch(() => {});
  ensureEditingMode();
}

function playFailSound() {
  if (!failMusic) return;
  if (audioUnlocked) failMusic.muted = false;
  failMusic.currentTime = 0;
  failMusic.volume = sfxVolume;
  failMusic.play().catch(() => {});
}

function playWinSound() {
  if (!winMusic) return;
  if (audioUnlocked) winMusic.muted = false;
  winMusic.currentTime = 0;
  winMusic.volume = sfxVolume;
  winMusic.play().catch(() => {});
}

function playSpikeSound() {
  if (!spikeMusic) return;
  if (audioUnlocked) spikeMusic.muted = false;
  spikeMusic.currentTime = 0;
  spikeMusic.volume = sfxVolume;
  spikeMusic.play().catch(() => {});
}

function detectTrapTriggers(heroes) {
  if (!Array.isArray(heroes) || heroes.length === 0) return;
  const prevRows = state.prevRows || [];
  const rows = state.dungeon.rows || [];
  for (const hero of heroes) {
    const prevRow = prevRows[hero.y];
    const row = rows[hero.y];
    if (!prevRow || !row) continue;
    if ((prevRow[hero.x] === "X" || prevRow[hero.x] === "^") && row[hero.x] !== prevRow[hero.x]) {
      playSpikeSound();
      break;
    }
  }
}

function showOverlay(id, title, subtitle) {
  const overlay = document.getElementById(id);
  if (!overlay) return;
  const text = overlay.querySelector(".endgame-text");
  const sub = overlay.querySelector(".endgame-sub");
  if (text) text.textContent = title;
  if (sub) sub.textContent = subtitle;
  overlay.classList.add("show");
  gamePaused = true;
  setAutoWave(false);
}

function hideOverlays() {
  const overlays = ["endgameOverlay", "victoryOverlay"];
  overlays.forEach(id => {
    const overlay = document.getElementById(id);
    if (overlay) overlay.classList.remove("show");
  });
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

function showWaveBanner(message) {
  const banner = document.getElementById("waveBanner");
  if (!banner) return;
  banner.textContent = message;
  banner.classList.add("show");
  window.clearTimeout(banner._timer);
  banner._timer = window.setTimeout(() => {
    banner.classList.remove("show");
  }, 1400);
}
