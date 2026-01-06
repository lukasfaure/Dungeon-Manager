async function loadDungeon() {
  const status = document.getElementById("status");
  const grid = document.getElementById("grid");

  try {
    const res = await fetch("/api/dungeon");
    if (!res.ok) throw new Error("HTTP " + res.status);

    const data = await res.json();
    status.textContent =
      `Grille: ${data.width}x${data.height} — Entry (${data.entry.x},${data.entry.y}) — Treasure (${data.treasure.x},${data.treasure.y})`;

    grid.innerHTML = "";
    for (const row of data.rows) {
      const div = document.createElement("div");
      div.className = "row";
      div.textContent = row;
      grid.appendChild(div);
    }
  } catch (e) {
    status.textContent = "Erreur: " + e.message;
  }
}

window.addEventListener("DOMContentLoaded", () => {
  loadDungeon();
});