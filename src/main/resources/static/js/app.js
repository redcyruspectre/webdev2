import { API_BASE, getJson } from "./api.js";

const state = {
  page: 0,
  size: 5,
  sort: "id",
  direction: "asc",
  species: "",
  totalPages: 0,
  totalElements: 0,
  selectedPetId: null,
};

const els = {
  apiOriginBadge: document.querySelector("#api-origin-badge"),
  filterForm: document.querySelector("#filter-form"),
  speciesInput: document.querySelector("#species-filter"),
  speciesDatalist: document.querySelector("#species-options"),
  sortSelect: document.querySelector("#sort-field"),
  directionSelect: document.querySelector("#sort-direction"),
  sizeSelect: document.querySelector("#page-size"),
  resetBtn: document.querySelector("#reset-filters-btn"),
  petsStatus: document.querySelector("#pets-status"),
  petsTableWrap: document.querySelector("#pets-table-wrap"),
  petsBody: document.querySelector("#pets-tbody"),
  pageSummary: document.querySelector("#page-summary"),
  prevPageBtn: document.querySelector("#prev-page-btn"),
  nextPageBtn: document.querySelector("#next-page-btn"),
  lookupForm: document.querySelector("#lookup-form"),
  lookupIdInput: document.querySelector("#lookup-pet-id"),
  detailStatus: document.querySelector("#detail-status"),
  detailContainer: document.querySelector("#pet-detail-container"),
  ownersStatus: document.querySelector("#owners-status"),
  ownersTableWrap: document.querySelector("#owners-table-wrap"),
  ownersBody: document.querySelector("#owners-tbody"),
  ownerDetailBox: document.querySelector("#owner-detail-box"),
  ownerDetailContent: document.querySelector("#owner-detail-content"),
};

function setBanner(element, variant, message) {
  if (!message) {
    element.hidden = true;
    element.textContent = "";
    element.className = "status-banner";
    return;
  }
  element.hidden = false;
  element.textContent = message;
  element.className = `status-banner status-${variant}`;
}

function createTextCell(text, isCode = false) {
  const td = document.createElement("td");
  if (isCode) {
    const span = document.createElement("span");
    span.className = "code-pill";
    span.textContent = text;
    td.appendChild(span);
  } else {
    td.textContent = text;
  }
  return td;
}

function appendDetailRow(dl, label, value) {
  const dt = document.createElement("dt");
  dt.textContent = label;
  const dd = document.createElement("dd");
  dd.textContent = value === null || value === undefined || value === "" ? "N/A" : String(value);
  dl.appendChild(dt);
  dl.appendChild(dd);
}

async function loadSpeciesOptions() {
  try {
    const speciesList = await getJson("/api/pets/species-list");
    if (!Array.isArray(speciesList)) {
      return;
    }
    els.speciesDatalist.replaceChildren();
    for (const species of speciesList) {
      const option = document.createElement("option");
      option.value = species;
      els.speciesDatalist.appendChild(option);
    }
  } catch {
    // Non-critical enhancement; filter input still works without autocomplete options.
  }
}

async function loadPets() {
  setBanner(els.petsStatus, "loading", "Loading clinic pets from API...");
  els.petsBody.replaceChildren();

  const params = new URLSearchParams({
    page: String(state.page),
    size: String(state.size),
    sort: state.sort,
    direction: state.direction,
  });

  if (state.species.trim() !== "") {
    params.set("species", state.species.trim());
  }

  try {
    const pageData = await getJson(`/api/pets?${params.toString()}`);
    if (!pageData || !Array.isArray(pageData.content)) {
      throw new Error("Unexpected paginated response: missing content array.");
    }

    const rows = pageData.content;
    state.totalElements = Number(pageData.totalElements ?? rows.length);
    state.totalPages = Number(pageData.totalPages ?? (rows.length > 0 ? 1 : 0));
    state.page = Number(pageData.number ?? state.page);

    if (rows.length === 0) {
      els.petsTableWrap.hidden = true;
      const filterNote = state.species.trim()
        ? `No pets found matching species "${state.species.trim()}".`
        : "No pets are currently registered in the clinic database.";
      setBanner(els.petsStatus, "empty", filterNote);
    } else {
      els.petsTableWrap.hidden = false;
      setBanner(els.petsStatus, "", "");

      for (const pet of rows) {
        const tr = document.createElement("tr");
        if (state.selectedPetId !== null && Number(pet.id) === Number(state.selectedPetId)) {
          tr.classList.add("selected-row");
        }

        tr.appendChild(createTextCell(String(pet.id)));
        tr.appendChild(createTextCell(pet.microchipNumber ?? "", true));
        tr.appendChild(createTextCell(pet.name ?? ""));
        tr.appendChild(createTextCell(pet.species ?? ""));
        tr.appendChild(createTextCell(pet.breed ?? ""));
        tr.appendChild(createTextCell(pet.ownerName ?? "Unassigned"));

        const actionTd = document.createElement("td");
        const viewBtn = document.createElement("button");
        viewBtn.type = "button";
        viewBtn.className = "btn btn-secondary btn-small";
        viewBtn.textContent = "Inspect";
        viewBtn.addEventListener("click", () => {
          els.lookupIdInput.value = String(pet.id);
          loadPetDetail(pet.id);
        });
        actionTd.appendChild(viewBtn);
        tr.appendChild(actionTd);

        els.petsBody.appendChild(tr);
      }
    }

    updatePaginationControls();
  } catch (error) {
    els.petsTableWrap.hidden = true;
    setBanner(
      els.petsStatus,
      "error",
      `Failed to load pets${error.status ? ` (HTTP ${error.status})` : ""}: ${error.message}`
    );
    state.totalElements = 0;
    state.totalPages = 0;
    updatePaginationControls();
  }
}

function updatePaginationControls() {
  const displayPage = state.totalPages === 0 ? 0 : state.page + 1;
  els.pageSummary.textContent = `Page ${displayPage} of ${state.totalPages} · ${state.totalElements} total record(s)`;
  els.prevPageBtn.disabled = state.page <= 0;
  els.nextPageBtn.disabled = state.totalPages === 0 || state.page + 1 >= state.totalPages;
}

async function loadPetDetail(petId) {
  const numericId = Number(petId);
  if (!Number.isInteger(numericId) || numericId <= 0) {
    els.detailContainer.replaceChildren();
    setBanner(els.detailStatus, "error", "Please enter a valid positive numeric Pet ID.");
    return;
  }

  state.selectedPetId = numericId;
  highlightSelectedPetRow();
  els.detailContainer.replaceChildren();
  setBanner(els.detailStatus, "loading", `Loading pet #${numericId}...`);

  try {
    const pet = await getJson(`/api/pets/${encodeURIComponent(numericId)}`);
    setBanner(els.detailStatus, "", "");

    const dl = document.createElement("dl");
    dl.className = "detail-list";
    appendDetailRow(dl, "Pet ID", pet.id);
    appendDetailRow(dl, "Microchip", pet.microchipNumber);
    appendDetailRow(dl, "Name", pet.name);
    appendDetailRow(dl, "Species", pet.species);
    appendDetailRow(dl, "Breed", pet.breed);
    appendDetailRow(dl, "Age (yrs)", pet.age);
    appendDetailRow(dl, "Owner", pet.ownerName ? `${pet.ownerName} (ID #${pet.ownerId})` : "Unassigned");
    appendDetailRow(dl, "Owner Email", pet.ownerEmail);

    els.detailContainer.replaceChildren(dl);
  } catch (error) {
    els.detailContainer.replaceChildren();
    if (error.status === 404) {
      setBanner(
        els.detailStatus,
        "error",
        `404 Not Found — ${error.message}`
      );
    } else {
      setBanner(
        els.detailStatus,
        "error",
        `Error loading pet #${numericId}${error.status ? ` (HTTP ${error.status})` : ""}: ${error.message}`
      );
    }
  }
}

function highlightSelectedPetRow() {
  for (const row of els.petsBody.querySelectorAll("tr")) {
    const firstCell = row.firstElementChild;
    const isMatch =
      firstCell &&
      state.selectedPetId !== null &&
      Number(firstCell.textContent) === Number(state.selectedPetId);
    row.classList.toggle("selected-row", Boolean(isMatch));
  }
}

async function loadOwners() {
  setBanner(els.ownersStatus, "loading", "Loading registered owners...");
  els.ownersBody.replaceChildren();

  try {
    const owners = await getJson("/api/owners");
    if (!Array.isArray(owners)) {
      throw new Error("Unexpected response: expected an array of owners.");
    }

    if (owners.length === 0) {
      els.ownersTableWrap.hidden = true;
      setBanner(els.ownersStatus, "empty", "No owners are currently registered.");
      return;
    }

    els.ownersTableWrap.hidden = false;
    setBanner(els.ownersStatus, "", "");

    for (const owner of owners) {
      const tr = document.createElement("tr");
      tr.appendChild(createTextCell(String(owner.id)));
      tr.appendChild(createTextCell(owner.fullName ?? ""));
      tr.appendChild(createTextCell(owner.phone ?? "N/A"));
      tr.appendChild(createTextCell(owner.email ?? "N/A"));
      tr.appendChild(createTextCell(String(owner.petCount ?? 0)));

      const actionTd = document.createElement("td");
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "btn btn-secondary btn-small";
      btn.textContent = "Details";
      btn.addEventListener("click", () => loadOwnerDetail(owner.id));
      actionTd.appendChild(btn);
      tr.appendChild(actionTd);

      els.ownersBody.appendChild(tr);
    }
  } catch (error) {
    els.ownersTableWrap.hidden = true;
    setBanner(
      els.ownersStatus,
      "error",
      `Failed to load owners${error.status ? ` (HTTP ${error.status})` : ""}: ${error.message}`
    );
  }
}

async function loadOwnerDetail(ownerId) {
  els.ownerDetailBox.hidden = false;
  els.ownerDetailContent.replaceChildren();

  const loadingP = document.createElement("p");
  loadingP.className = "placeholder-note";
  loadingP.textContent = `Loading owner #${ownerId}...`;
  els.ownerDetailContent.appendChild(loadingP);

  try {
    const owner = await getJson(`/api/owners/${encodeURIComponent(ownerId)}`);
    const dl = document.createElement("dl");
    dl.className = "detail-list";
    appendDetailRow(dl, "Owner ID", owner.id);
    appendDetailRow(dl, "Full Name", owner.fullName);
    appendDetailRow(dl, "Phone", owner.phone);
    appendDetailRow(dl, "Email", owner.email);
    appendDetailRow(dl, "Registered Pets", owner.petCount);
    els.ownerDetailContent.replaceChildren(dl);
  } catch (error) {
    const errP = document.createElement("p");
    errP.className = "status-banner status-error";
    errP.textContent = `Could not load owner #${ownerId}: ${error.message}`;
    els.ownerDetailContent.replaceChildren(errP);
  }
}

function applyInitialQueryParams() {
  const urlParams = new URLSearchParams(window.location.search);
  const species = urlParams.get("species");
  const sort = urlParams.get("sort");
  const direction = urlParams.get("direction");
  const size = urlParams.get("size");
  const petId = urlParams.get("petId");

  if (species !== null) {
    state.species = species;
    els.speciesInput.value = species;
  }
  if (sort) {
    state.sort = sort;
    els.sortSelect.value = sort;
  }
  if (direction) {
    state.direction = direction;
    els.directionSelect.value = direction;
  }
  if (size && Number(size) > 0) {
    state.size = Number(size);
    els.sizeSelect.value = String(state.size);
  }
  return petId;
}

function wireEvents() {
  els.filterForm.addEventListener("submit", (event) => {
    event.preventDefault();
    state.page = 0;
    state.species = els.speciesInput.value;
    state.sort = els.sortSelect.value;
    state.direction = els.directionSelect.value;
    state.size = Number(els.sizeSelect.value);
    loadPets();
  });

  els.resetBtn.addEventListener("click", () => {
    state.page = 0;
    state.species = "";
    state.sort = "id";
    state.direction = "asc";
    state.size = 5;
    els.speciesInput.value = "";
    els.sortSelect.value = "id";
    els.directionSelect.value = "asc";
    els.sizeSelect.value = "5";
    loadPets();
  });

  els.prevPageBtn.addEventListener("click", () => {
    if (state.page > 0) {
      state.page -= 1;
      loadPets();
    }
  });

  els.nextPageBtn.addEventListener("click", () => {
    if (state.page + 1 < state.totalPages) {
      state.page += 1;
      loadPets();
    }
  });

  els.lookupForm.addEventListener("submit", (event) => {
    event.preventDefault();
    loadPetDetail(els.lookupIdInput.value);
  });
}

async function init() {
  const targetOrigin = API_BASE || window.location.origin;
  els.apiOriginBadge.textContent = `API: ${targetOrigin}/api`;

  wireEvents();
  const initialPetId = applyInitialQueryParams();

  await Promise.all([loadSpeciesOptions(), loadPets(), loadOwners()]);

  if (initialPetId) {
    els.lookupIdInput.value = initialPetId;
    await loadPetDetail(initialPetId);
  }
}

init();
