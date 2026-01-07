// State
let state = {
  selectedTile: "FloorTile",
  mode: "place",
  dungeonWidth: 32,
  dungeonHeight: 32
};

// --- UI HELPERS ---
function showToast(message, type = "info") {
  const container = document.getElementById("toast-container");
  const toast = document.createElement("div");
  toast.className = `toast ${type}`;
  toast.textContent = message;
  container.appendChild(toast);
  setTimeout(() => {
    toast.style.animation = "fadeOut 0.3s forwards";
    setTimeout(() => toast.remove(), 300);
  }, 3000);
}

function updateStatus(msg) {
  document.getElementById("status").textContent = msg;
}

// --- LOGIQUE API ---

async function loadDungeon() {
  updateStatus("Synchronisation...");
  try {
    const res = await fetch("/api/dungeon");
    const data = await res.json();
    
    // Au premier chargement, on construit toute la grille
    const grid = document.getElementById("grid");
    if (grid.children.length === 0) {
      buildInitialGrid(data);
    } else {
      // Les fois suivantes, on met juste à jour le contenu (ANTI-LAG)
      updateGridContent(data);
    }
    
    updateStatus(`Connecté. Taille: ${data.width}x${data.height}`);
  } catch (e) {
    console.error(e);
  }
}

async function sendAction(x, y, isDelete = false) {
  const url = "/api/tiles";
  const method = isDelete ? "DELETE" : "POST";
  const payload = isDelete ? { x, y } : { x, y, tile: state.selectedTile };

  try {
    const res = await fetch(url, {
      method: method,
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });
    const result = await res.json();

    if (result.success) {
      // OPTIMISATION : On ne recharge pas tout le donjon !
      // On met à jour visuellement la case concernée immédiatement
      // Le backend reste la source de vérité, mais on triche pour la fluidité
      updateSingleCell(x, y, isDelete ? "FloorTile" : state.selectedTile);
      
      // On recharge silencieusement en arrière-plan pour être sûr
      // (Optionnel, tu peux commenter la ligne suivante pour fluidité max)
      // loadDungeon(); 
    } else {
      showToast(result.message || "Action impossible", "error");
    }
  } catch (e) {
    console.error(e);
  }
}

// --- MOTEUR RENDU OPTIMISÉ ---

// Construit les 1024 divs UNE SEULE FOIS au démarrage
function buildInitialGrid(data) {
  const grid = document.getElementById("grid");
  grid.innerHTML = "";
  
  // Setup CSS Grid
  grid.style.gridTemplateColumns = `repeat(${data.width}, 40px)`;
  grid.style.gridTemplateRows = `repeat(${data.height}, 40px)`;

  for (let y = 0; y < data.height; y++) {
    for (let x = 0; x < data.width; x++) {
      const cell = document.createElement("div");
      cell.className = "cell";
      cell.id = `cell-${x}-${y}`; // ID unique pour accès rapide
      cell.dataset.x = x;
      cell.dataset.y = y;
      
      // Events
      cell.addEventListener("click", () => {
        if (state.mode === 'place') sendAction(x, y, false);
        else sendAction(x, y, true);
      });
      cell.addEventListener("contextmenu", (e) => {
        e.preventDefault();
        sendAction(x, y, true);
      });

      // Structure Voxel (vide par défaut)
      cell.innerHTML = `
  <div class="face face-floor"></div>
  <div class="face face-top"></div>
  <div class="face face-front"></div>
  <div class="face face-back"></div>
  <div class="face face-right"></div>
  <div class="face face-left"></div>
`;
      
      grid.appendChild(cell);
    }
  }
  // Une fois la structure vide créée, on la remplit
  updateGridContent(data);
}

// Met à jour tout le donjon sans détruire les divs
function updateGridContent(data) {
  data.rows.forEach((rowStr, y) => {
    for (let x = 0; x < rowStr.length; x++) {
      const char = rowStr[x];
      let type = getTileClassFromSymbol(char);
      if (char === 'H' || char === 'M') type = 'FloorTile';
      
      updateSingleCellVisuals(x, y, type, char);
    }
  });
}

// Mise à jour d'une seule case (Appelé par le clic utilisateur)
function updateSingleCell(x, y, type) {
  // On suppose qu'il n'y a pas d'occupant lors d'un edit manuel pour simplifier
  updateSingleCellVisuals(x, y, type, getSymbolFromClass(type));
}

function updateSingleCellVisuals(x, y, type, char) {
  const cell = document.getElementById(`cell-${x}-${y}`);
  if (!cell) return;

  // On change juste l'attribut data-type, le CSS fait le reste !
  cell.dataset.type = type;

  // Gestion des faces visibles via CSS (display none/block géré par le type)
  // WallTile affiche tout, FloorTile n'affiche que le sol.
  // Mais pour optimiser, on peut aussi vider le html des occupants
  const container = cell.querySelector('.occupant-container');
  container.innerHTML = "";

  if (char === 'H') {
    container.innerHTML = '<div class="billboard occupant-hero"></div>';
  } else if (char === 'M') {
    container.innerHTML = '<div class="billboard occupant-monster"></div>';
  }
}

// --- UTILS ---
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

function getSymbolFromClass(cls) {
   if(cls === 'WallTile') return '#';
   if(cls === 'TrapTile') return 'X';
   if(cls === 'EntryTile') return 'E';
   if(cls === 'TreasureTile') return 'T';
   return '.';
}

// --- INITIALIZATION ---
function bindEvents() {
  document.getElementById("modePlace").addEventListener("click", () => {
     state.mode = "place";
     document.getElementById("modePlace").classList.add("active");
     document.getElementById("modeRemove").classList.remove("active");
  });
  document.getElementById("modeRemove").addEventListener("click", () => {
     state.mode = "remove";
     document.getElementById("modeRemove").classList.add("active");
     document.getElementById("modePlace").classList.remove("active");
  });

  document.querySelectorAll(".btn-tile").forEach(btn => {
    btn.addEventListener("click", () => {
        state.selectedTile = btn.dataset.tile;
        document.querySelectorAll(".btn-tile").forEach(b => b.classList.remove("active"));
        btn.classList.add("active");
    });
  });

  document.getElementById("reload").addEventListener("click", loadDungeon);

  // BOUTON 3D
  const btn3d = document.getElementById("toggle3D");
  btn3d.addEventListener("click", () => {
      const container = document.querySelector(".dungeon-container");
      container.classList.toggle("flat-view"); // On bascule la classe 2D
      
      const is2D = container.classList.contains("flat-view");
      btn3d.textContent = is2D ? "Activer Vue 3D" : "Désactiver Vue 3D";
      btn3d.classList.toggle("active", !is2D);
  });
}

window.addEventListener("DOMContentLoaded", () => {
  bindEvents();
  loadDungeon();
});