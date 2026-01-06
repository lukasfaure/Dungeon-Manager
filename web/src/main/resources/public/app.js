let selectedTile = "FloorTile";
let mode = "place"; // place | remove

function setMessage(msg) {
  const el = document.getElementById("apiMessage");
  el.textContent = msg || "";
}

function setSelectedTile(tileName) {
  selectedTile = tileName;
  document.getElementById("selectedTile").textContent = tileName;

  // bouton active
  document.querySelectorAll("button[data-tile]").forEach(b => {
    b.classList.toggle("active", b.dataset.tile === tileName);
  });
}

function setMode(newMode) {
  mode = newMode;
  const placeBtn = document.getElementById("modePlace");
  const removeBtn = document.getElementById("modeRemove");

  placeBtn.classList.toggle("active", mode === "place");
  removeBtn.classList.toggle("active", mode === "remove");

  // style danger sur remove
  removeBtn.classList.toggle("btn-danger", mode === "remove");
}

async function loadDungeon() {
  const status = document.getElementById("status");
  const grid = document.getElementById("grid");

  setMessage("");

  try {
    const res = await fetch("/api/dungeon");
    if (!res.ok) throw new Error("HTTP " + res.status);

    const data = await res.json();
    status.textContent =
      `Grille: ${data.width}x${data.height} — Entry (${data.entry.x},${data.entry.y}) — Treasure (${data.treasure.x},${data.treasure.y})`;

    // Render grid
    grid.innerHTML = "";
    // rows = tableau de strings (32 chars)
    for (let y = 0; y < data.rows.length; y++) {
      const row = data.rows[y];
      for (let x = 0; x < row.length; x++) {
        const sym = row[x];

        const cell = document.createElement("div");
        cell.className = "cell";
        cell.dataset.x = String(x);
        cell.dataset.y = String(y);
        cell.dataset.symbol = sym;
        cell.textContent = sym;

        cell.addEventListener("click", () => onCellClick(x, y));
        grid.appendChild(cell);
      }
    }
  } catch (e) {
    status.textContent = "Erreur: " + e.message;
  }
}

async function onCellClick(x, y) {
  setMessage("");

  try {
    if (mode === "place") {
      // Payload : nom de la tuile (classe)
      const payload = { x, y, tile: selectedTile };

      const res = await fetch("/api/tiles", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      });

      const txt = await res.text();
      // Si l’API n’est pas encore prête, on affiche le message brut
      setMessage(`POST /api/tiles (${x},${y}) → ${res.status} ${txt}`);

    } else {
      const payload = { x, y };

      const res = await fetch("/api/tiles", {
        method: "DELETE",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      });

      const txt = await res.text();
      setMessage(`DELETE /api/tiles (${x},${y}) → ${res.status} ${txt}`);
    }

    // refresh après tentative (même si 501, on garde un comportement stable)
    await loadDungeon();

  } catch (e) {
    setMessage("Erreur: " + e.message);
  }
}

function bindUI() {
  // boutons tiles
  document.querySelectorAll("button[data-tile]").forEach(btn => {
    btn.addEventListener("click", () => setSelectedTile(btn.dataset.tile));
  });

  // modes
  document.getElementById("modePlace").addEventListener("click", () => setMode("place"));
  document.getElementById("modeRemove").addEventListener("click", () => setMode("remove"));

  // reload
  document.getElementById("reload").addEventListener("click", () => loadDungeon());

  // defaults
  setSelectedTile("FloorTile");
  setMode("place");
}

window.addEventListener("DOMContentLoaded", async () => {
  bindUI();
  await loadDungeon();
});