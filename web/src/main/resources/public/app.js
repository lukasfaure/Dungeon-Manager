/**
 * DUNGEON MANAGER - CLIENT CONTROLLER
 * Architect Edition
 */

// State
let state = {
  selectedTile: "FloorTile",
  mode: "place", // 'place' | 'remove'
  isDragging: false
};

// --- UI HELPERS ---

function showToast(message, type = "info") {
  const container = document.getElementById("toast-container");
  const toast = document.createElement("div");
  toast.className = `toast ${type}`;
  toast.textContent = message;

  container.appendChild(toast);

  // Auto remove
  setTimeout(() => {
    toast.style.animation = "fadeOut 0.3s forwards";
    setTimeout(() => toast.remove(), 300);
  }, 3000);
}

function log(msg) {
  const el = document.getElementById("apiMessage");
  const time = new Date().toLocaleTimeString();
  el.innerHTML = `[${time}] ${msg}<br>` + el.innerHTML;
}

function updateStatus(msg) {
  document.getElementById("status").textContent = msg;
}

// --- CORE LOGIC ---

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

// --- API INTERACTIONS ---

async function loadDungeon() {
  updateStatus("Synchronisation...");
  try {
    const res = await fetch("/api/dungeon");
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    
    const data = await res.json();
    renderGrid(data);
    updateStatus(`Connecté. Taille: ${data.width}x${data.height}`);
  } catch (e) {
    updateStatus("Erreur de connexion");
    showToast("Impossible de charger le donjon", "error");
    console.error(e);
  }
}

/**
 * Envoie une modification au serveur.
 * Gère le EditResultDto { success, message, errorCode, data }
 */
async function sendAction(x, y, isDelete = false) {
  const url = "/api/tiles";
  const method = isDelete ? "DELETE" : "POST";
  const payload = { x, y };
  
  // Si c'est un ajout, on ajoute le type de tile
  if (!isDelete) {
    payload.tile = state.selectedTile;
  }

  // Optimistic UI : On pourrait mettre à jour visuellement tout de suite,
  // mais vu que c'est un projet étudiant, on attend la réponse pour être sûr (Single Source of Truth).
  
  try {
    const res = await fetch(url, {
      method: method,
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });

    // Lecture de la réponse JSON (EditResultDto)
    // Si le serveur renvoie 400/500, on espère qu'il renvoie quand même le JSON
    const result = await res.json();

    if (result.success) {
      // Succès
      log(`${method} [${x},${y}] : OK`);
      // On recharge la grille pour voir le résultat validé par le core
      await loadDungeon();
    } else {
      // Erreur métier (ex: "Case occupée", "Héros bloque")
      log(`${method} [${x},${y}] : ERREUR ${result.errorCode}`);
      showToast(result.message || "Action impossible", "error");
    }

  } catch (e) {
    log("Erreur réseau");
    console.error(e);
  }
}

// --- RENDERING ---

/**
 * Convertit les symboles ASCII en classes CSS visuelles
 */
function getTileClassFromSymbol(sym) {
  switch (sym) {
    case '#': return 'WallTile';
    case '.': return 'FloorTile';
    case 'X': return 'TrapTile';
    case 'E': return 'EntryTile';
    case 'T': return 'TreasureTile';
    default: return 'FloorTile';
  }
}

function renderGrid(dungeonData) {
  const grid = document.getElementById("grid");
  grid.innerHTML = "";

  // Mapping des occupants (si disponibles dans le JSON, sinon on se base sur les symboles)
  // Note: Ton backend actuel renvoie "rows" (tableau de strings).
  
  dungeonData.rows.forEach((rowStr, y) => {
    for (let x = 0; x < rowStr.length; x++) {
      const char = rowStr[x];
      
      const cell = document.createElement("div");
      cell.className = "cell";
      cell.dataset.x = x;
      cell.dataset.y = y;
      
      // Logique d'affichage
      if (char === 'H') {
        // C'est un héros, mais qu'y a-t-il dessous ? Supposons Floor pour l'instant
        cell.dataset.type = 'FloorTile'; 
        const hero = document.createElement("div");
        hero.className = "occupant-hero";
        cell.appendChild(hero);
      } else if (char === 'M') {
        cell.dataset.type = 'FloorTile'; 
        const monster = document.createElement("div");
        monster.className = "occupant-monster";
        cell.appendChild(monster);
      } else {
        cell.dataset.type = getTileClassFromSymbol(char);
      }

      // Events
      // Clic Gauche : Action principale (selon le mode)
      cell.addEventListener("click", () => {
        if (state.mode === 'place') sendAction(x, y, false);
        else sendAction(x, y, true);
      });

      // Clic Droit : Toujours supprimer (raccourci UX)
      cell.addEventListener("contextmenu", (e) => {
        e.preventDefault();
        sendAction(x, y, true); // Force delete
      });

      grid.appendChild(cell);
    }
  });
}

// --- INITIALIZATION ---

function bindEvents() {
  // Mode switcher
  document.getElementById("modePlace").addEventListener("click", () => setMode("place"));
  document.getElementById("modeRemove").addEventListener("click", () => setMode("remove"));

  // Tile palette
  document.querySelectorAll(".btn-tile").forEach(btn => {
    btn.addEventListener("click", () => setSelectedTile(btn.dataset.tile));
  });

  // Reload
  document.getElementById("reload").addEventListener("click", loadDungeon);
}

window.addEventListener("DOMContentLoaded", () => {
  bindEvents();
  loadDungeon();
});

// ... (ton code existant) ...

function bindEvents() {
  // Mode switcher
  document.getElementById("modePlace").addEventListener("click", () => setMode("place"));
  document.getElementById("modeRemove").addEventListener("click", () => setMode("remove"));

  // Tile palette
  document.querySelectorAll(".btn-tile").forEach(btn => {
    btn.addEventListener("click", () => setSelectedTile(btn.dataset.tile));
  });

  // Reload
  document.getElementById("reload").addEventListener("click", loadDungeon);

  // --- AJOUT VUE 3D ---
  const btn3d = document.getElementById("toggle3D");
  if(btn3d) {
    btn3d.addEventListener("click", () => {
        document.querySelector(".dungeon-container").classList.toggle("iso-view");
        btn3d.classList.toggle("active");
        
        // Petit feedback visuel
        if (btn3d.classList.contains("active")) {
          btn3d.textContent = "⚠ Désactiver Vue 3D";
        } else {
          btn3d.textContent = "⚠ Activer Vue 3D (Beta)";
        }
    });
  }
}

window.addEventListener("DOMContentLoaded", () => {
  bindEvents();
  loadDungeon();
});