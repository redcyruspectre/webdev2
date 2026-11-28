import {
  API_BASE,
  clearCsrfCache,
  deleteRequest,
  getJson,
  patchJson,
  postJson,
  putJson,
  refreshCsrfToken,
  setUnauthorizedHandler,
} from "./api.js";

const state = {
  currentUser: null,
  activeTab: "pets",
  page: 0,
  size: 5,
  sort: "id",
  direction: "asc",
  species: "",
  totalPages: 0,
  totalElements: 0,
  selectedPetId: null,
  initialPetId: null,
  editingPetSnapshot: null,
  editingOwnerSnapshot: null,
  ownersCache: [],
  vetsCache: [],
  pendingConfirmAction: null,
};

const els = {
  apiOriginBadge: document.querySelector("#api-origin-badge"),
  authUserBar: document.querySelector("#auth-user-bar"),
  currentUserName: document.querySelector("#current-user-name"),
  currentUserRole: document.querySelector("#current-user-role"),
  logoutBtn: document.querySelector("#logout-btn"),
  mainTabBar: document.querySelector("#main-tab-bar"),
  authShell: document.querySelector("#auth-shell"),
  appWorkspace: document.querySelector("#app-workspace"),
  roleNoticeBanner: document.querySelector("#role-notice-banner"),
  managerOnlyElements: Array.from(document.querySelectorAll(".manager-only")),

  // Login form
  loginForm: document.querySelector("#login-form"),
  loginUsername: document.querySelector("#login-username"),
  loginPassword: document.querySelector("#login-password"),
  loginSubmitBtn: document.querySelector("#login-submit-btn"),
  loginStatus: document.querySelector("#login-status"),

  // Tabs
  tabButtons: Array.from(document.querySelectorAll(".tab-btn")),
  tabPanels: {
    pets: document.querySelector("#panel-pets"),
    owners: document.querySelector("#panel-owners"),
    appointments: document.querySelector("#panel-appointments"),
  },

  // Pets list & detail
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

  // Pet form
  petFormTitle: document.querySelector("#pet-form-title"),
  petFormModeHint: document.querySelector("#pet-form-mode-hint"),
  petFormStatus: document.querySelector("#pet-form-status"),
  petForm: document.querySelector("#pet-form"),
  petEditId: document.querySelector("#pet-edit-id"),
  petMicrochip: document.querySelector("#pet-microchip"),
  petName: document.querySelector("#pet-name"),
  petSpecies: document.querySelector("#pet-species"),
  petBreed: document.querySelector("#pet-breed"),
  petAge: document.querySelector("#pet-age"),
  petOwnerSelect: document.querySelector("#pet-owner-select"),
  petOwnerEmail: document.querySelector("#pet-owner-email"),
  petSubmitBtn: document.querySelector("#pet-submit-btn"),
  petPatchBtn: document.querySelector("#pet-patch-btn"),
  petCancelBtn: document.querySelector("#pet-cancel-btn"),

  // Owners list & form
  ownersStatus: document.querySelector("#owners-status"),
  ownersTableWrap: document.querySelector("#owners-table-wrap"),
  ownersBody: document.querySelector("#owners-tbody"),
  ownerFormTitle: document.querySelector("#owner-form-title"),
  ownerFormModeHint: document.querySelector("#owner-form-mode-hint"),
  ownerFormStatus: document.querySelector("#owner-form-status"),
  ownerForm: document.querySelector("#owner-form"),
  ownerEditId: document.querySelector("#owner-edit-id"),
  ownerFullName: document.querySelector("#owner-fullname"),
  ownerPhone: document.querySelector("#owner-phone"),
  ownerEmail: document.querySelector("#owner-email"),
  ownerSubmitBtn: document.querySelector("#owner-submit-btn"),
  ownerPatchBtn: document.querySelector("#owner-patch-btn"),
  ownerCancelBtn: document.querySelector("#owner-cancel-btn"),

  // Atomic booking workflow
  vetsStatus: document.querySelector("#vets-status"),
  vetsTableWrap: document.querySelector("#vets-table-wrap"),
  vetsBody: document.querySelector("#vets-tbody"),
  apptsStatus: document.querySelector("#appts-status"),
  apptsTableWrap: document.querySelector("#appts-table-wrap"),
  apptsBody: document.querySelector("#appts-tbody"),
  bookingStatus: document.querySelector("#booking-status"),
  bookingForm: document.querySelector("#booking-form"),
  bookingPetSelect: document.querySelector("#booking-pet-select"),
  bookingVetSelect: document.querySelector("#booking-vet-select"),
  bookingDatetime: document.querySelector("#booking-datetime"),
  bookingReason: document.querySelector("#booking-reason"),
  bookingSubmitBtn: document.querySelector("#booking-submit-btn"),
  bookingResetBtn: document.querySelector("#booking-reset-btn"),

  // Confirm modal
  confirmDialog: document.querySelector("#confirm-dialog"),
  confirmTitle: document.querySelector("#confirm-title"),
  confirmMessage: document.querySelector("#confirm-message"),
  confirmProceedBtn: document.querySelector("#confirm-proceed-btn"),
  confirmCancelBtn: document.querySelector("#confirm-cancel-btn"),
};

/* ---------- Shared UI Helpers (textContent only, zero innerHTML) ---------- */

function isManager() {
  return Boolean(state.currentUser && state.currentUser.role === "CLINIC_MANAGER");
}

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

function createTextCell(text, pillClass = "") {
  const td = document.createElement("td");
  if (pillClass) {
    const span = document.createElement("span");
    span.className = pillClass;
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
  dd.textContent =
    value === null || value === undefined || value === "" ? "N/A" : String(value);
  dl.appendChild(dt);
  dl.appendChild(dd);
}

function clearFormErrors(form, errorAttr) {
  for (const el of form.querySelectorAll(`[${errorAttr}]`)) {
    el.hidden = true;
    el.textContent = "";
  }
  for (const input of form.querySelectorAll(".input-invalid")) {
    input.classList.remove("input-invalid");
  }
}

function renderFieldErrors(form, errorAttr, fieldErrors) {
  if (!Array.isArray(fieldErrors) || fieldErrors.length === 0) return;
  const grouped = new Map();
  for (const err of fieldErrors) {
    if (!err || !err.field) continue;
    const prev = grouped.get(err.field);
    grouped.set(err.field, prev ? `${prev} ${err.message}` : err.message);
  }
  for (const [field, msg] of grouped.entries()) {
    const errorEl = form.querySelector(`[${errorAttr}="${field}"]`);
    if (errorEl) {
      errorEl.textContent = msg;
      errorEl.hidden = false;
    }
    const inputEl = form.querySelector(`[name="${field}"]`);
    if (inputEl) {
      inputEl.classList.add("input-invalid");
    }
  }
}

function formatErrorMessage(error) {
  if (error.status === 0) return error.message;
  const prefix = error.status ? `HTTP ${error.status} — ` : "";
  return `${prefix}${error.message}`;
}

function switchTab(tabName) {
  if (!els.tabPanels[tabName]) tabName = "pets";
  state.activeTab = tabName;
  for (const btn of els.tabButtons) {
    const active = btn.dataset.tab === tabName;
    btn.classList.toggle("active", active);
    btn.setAttribute("aria-selected", String(active));
    btn.tabIndex = active ? 0 : -1;
  }
  for (const [key, panel] of Object.entries(els.tabPanels)) {
    panel.hidden = key !== tabName;
  }
}

function askDeleteConfirmation(title, message, onConfirm) {
  els.confirmTitle.textContent = title;
  els.confirmMessage.textContent = message;
  state.pendingConfirmAction = onConfirm;
  if (typeof els.confirmDialog.showModal === "function") {
    els.confirmDialog.showModal();
  } else {
    onConfirm();
  }
}

/* ---------- Authentication & Role-Aware Shell ---------- */

function showLoginScreen(bannerMessage = "", variant = "empty") {
  state.currentUser = null;
  els.authUserBar.hidden = true;
  els.mainTabBar.hidden = true;
  els.appWorkspace.hidden = true;
  els.authShell.hidden = false;
  els.petsBody.replaceChildren();
  els.ownersBody.replaceChildren();
  els.vetsBody.replaceChildren();
  els.apptsBody.replaceChildren();
  if (bannerMessage) {
    setBanner(els.loginStatus, variant, bannerMessage);
  } else {
    setBanner(els.loginStatus, "", "");
  }
}

function applyAuthenticatedShell(user) {
  state.currentUser = user;
  els.currentUserName.textContent = user.fullName || user.username;
  els.currentUserRole.textContent = user.role;
  els.currentUserRole.className =
    user.role === "CLINIC_MANAGER" ? "role-tag" : "role-tag role-reader";

  const manager = isManager();
  for (const node of els.managerOnlyElements) {
    node.hidden = !manager;
  }

  if (!manager) {
    setBanner(
      els.roleNoticeBanner,
      "empty",
      `Signed in as ${user.username} (${user.role} — read-only). Create, edit, delete, and booking actions require CLINIC_MANAGER and are strictly enforced by Spring Security on the backend.`
    );
  } else {
    setBanner(els.roleNoticeBanner, "", "");
  }

  els.authShell.hidden = true;
  els.authUserBar.hidden = false;
  els.mainTabBar.hidden = false;
  els.appWorkspace.hidden = false;
}

async function handleLoginSubmit(event) {
  event.preventDefault();
  clearFormErrors(els.loginForm, "data-login-error");

  const username = els.loginUsername.value.trim();
  const password = els.loginPassword.value;

  els.loginSubmitBtn.disabled = true;
  els.loginSubmitBtn.textContent = "Signing in...";
  setBanner(els.loginStatus, "loading", "Authenticating session...");

  try {
    await refreshCsrfToken();
    const user = await postJson(
      "/api/auth/login",
      { username, password },
      { skipAuthRedirect: true }
    );
    // Rotate in-memory CSRF token after authentication state change
    await refreshCsrfToken();
    els.loginPassword.value = "";
    setBanner(els.loginStatus, "", "");
    applyAuthenticatedShell(user);
    await loadAllWorkspaceData();
  } catch (error) {
    renderFieldErrors(els.loginForm, "data-login-error", error.fieldErrors);
    setBanner(els.loginStatus, "error", formatErrorMessage(error));
  } finally {
    els.loginSubmitBtn.disabled = false;
    els.loginSubmitBtn.textContent = "Sign In";
  }
}

async function handleLogout() {
  els.logoutBtn.disabled = true;
  try {
    await postJson("/api/auth/logout", {}, { skipAuthRedirect: true });
  } catch {
    // Even if session already expired, return cleanly to sign-in screen
  } finally {
    clearCsrfCache();
    els.logoutBtn.disabled = false;
    resetPetForm(true);
    resetOwnerForm(true);
    showLoginScreen("Signed out successfully. Server session invalidated.", "success");
    await refreshCsrfToken().catch(() => {});
  }
}

async function loadAllWorkspaceData() {
  await Promise.all([
    loadSpeciesOptions(),
    loadOwners(),
    loadPets(),
    loadBookingPetOptions(),
    loadVeterinarians(),
    loadAppointments(),
  ]);

  if (state.initialPetId) {
    els.lookupIdInput.value = state.initialPetId;
    await loadPetDetail(state.initialPetId);
    state.initialPetId = null;
  }
}

/* ---------- Species Autocomplete ---------- */

async function loadSpeciesOptions() {
  try {
    const speciesList = await getJson("/api/pets/species-list");
    if (!Array.isArray(speciesList)) return;
    els.speciesDatalist.replaceChildren();
    for (const species of speciesList) {
      const option = document.createElement("option");
      option.value = species;
      els.speciesDatalist.appendChild(option);
    }
  } catch {
    // Non-critical autocomplete enhancement
  }
}

/* ---------- Pets CRUD ---------- */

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

    if (rows.length === 0 && state.page > 0) {
      state.page = Math.max(0, state.totalPages - 1);
      return loadPets();
    }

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
        tr.appendChild(createTextCell(pet.microchipNumber ?? "", "code-pill"));
        tr.appendChild(createTextCell(pet.name ?? ""));
        tr.appendChild(createTextCell(pet.species ?? ""));
        tr.appendChild(createTextCell(pet.breed ?? "—"));
        tr.appendChild(createTextCell(pet.ownerName ?? "Unassigned"));

        const actionTd = document.createElement("td");
        const btnWrap = document.createElement("div");
        btnWrap.className = "row-actions";

        const inspectBtn = document.createElement("button");
        inspectBtn.type = "button";
        inspectBtn.className = "btn btn-secondary btn-small";
        inspectBtn.textContent = "Inspect";
        inspectBtn.addEventListener("click", () => {
          els.lookupIdInput.value = String(pet.id);
          loadPetDetail(pet.id);
        });
        btnWrap.appendChild(inspectBtn);

        if (isManager()) {
          const editBtn = document.createElement("button");
          editBtn.type = "button";
          editBtn.className = "btn btn-outline-accent btn-small";
          editBtn.textContent = "Edit";
          editBtn.addEventListener("click", () => populatePetFormForEdit(pet));

          const deleteBtn = document.createElement("button");
          deleteBtn.type = "button";
          deleteBtn.className = "btn btn-danger btn-small";
          deleteBtn.textContent = "Delete";
          deleteBtn.addEventListener("click", () => {
            askDeleteConfirmation(
              "Delete Pet Record",
              `Are you sure you want to permanently delete "${pet.name}" (ID #${pet.id}, Microchip ${pet.microchipNumber})?`,
              () => performDeletePet(pet)
            );
          });
          btnWrap.append(editBtn, deleteBtn);
        }

        actionTd.appendChild(btnWrap);
        tr.appendChild(actionTd);
        els.petsBody.appendChild(tr);
      }
    }

    updatePaginationControls();
  } catch (error) {
    els.petsTableWrap.hidden = true;
    setBanner(els.petsStatus, "error", `Failed to load pets: ${formatErrorMessage(error)}`);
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
    appendDetailRow(
      dl,
      "Owner",
      pet.ownerName ? `${pet.ownerName} (ID #${pet.ownerId})` : "Unassigned"
    );
    appendDetailRow(dl, "Owner Email", pet.ownerEmail);
    els.detailContainer.replaceChildren(dl);
  } catch (error) {
    els.detailContainer.replaceChildren();
    if (error.status === 404) {
      setBanner(els.detailStatus, "error", `404 Not Found — ${error.message}`);
    } else {
      setBanner(
        els.detailStatus,
        "error",
        `Error loading pet #${numericId}: ${formatErrorMessage(error)}`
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

function populatePetFormForEdit(pet) {
  clearFormErrors(els.petForm, "data-pet-error");
  setBanner(els.petFormStatus, "", "");

  state.editingPetSnapshot = { ...pet };
  els.petEditId.value = String(pet.id);
  els.petMicrochip.value = pet.microchipNumber ?? "";
  els.petName.value = pet.name ?? "";
  els.petSpecies.value = pet.species ?? "";
  els.petBreed.value = pet.breed ?? "";
  els.petAge.value = pet.age !== null && pet.age !== undefined ? String(pet.age) : "";
  els.petOwnerSelect.value =
    pet.ownerId !== null && pet.ownerId !== undefined ? String(pet.ownerId) : "";
  els.petOwnerEmail.value = pet.ownerEmail ?? "";

  els.petFormTitle.textContent = `Edit Pet #${pet.id} (${pet.name})`;
  els.petFormModeHint.textContent = `PUT /api/pets/${pet.id} (full) or PATCH (partial)`;
  els.petSubmitBtn.textContent = "Update Pet (PUT)";
  els.petPatchBtn.hidden = false;
  els.petMicrochip.focus();
}

function resetPetForm(clearBanner = true) {
  state.editingPetSnapshot = null;
  els.petEditId.value = "";
  els.petForm.reset();
  clearFormErrors(els.petForm, "data-pet-error");
  if (clearBanner) setBanner(els.petFormStatus, "", "");
  els.petFormTitle.textContent = "Register New Pet";
  els.petFormModeHint.textContent = "POST /api/pets (CLINIC_MANAGER)";
  els.petSubmitBtn.textContent = "Create Pet (POST)";
  els.petPatchBtn.hidden = true;
}

function buildFullPetPayload() {
  const ageRaw = els.petAge.value.trim();
  const ownerRaw = els.petOwnerSelect.value.trim();
  const emailRaw = els.petOwnerEmail.value.trim();
  const breedRaw = els.petBreed.value.trim();

  return {
    microchipNumber: els.petMicrochip.value.trim(),
    name: els.petName.value.trim(),
    species: els.petSpecies.value.trim(),
    breed: breedRaw === "" ? null : breedRaw,
    age: ageRaw === "" ? null : Number(ageRaw),
    ownerId: ownerRaw === "" ? null : Number(ownerRaw),
    ownerEmail: emailRaw === "" ? null : emailRaw,
  };
}

function buildChangedPetPatchPayload() {
  const current = buildFullPetPayload();
  const snap = state.editingPetSnapshot || {};
  const diff = {};
  for (const key of ["microchipNumber", "name", "species", "breed", "age", "ownerId", "ownerEmail"]) {
    const origVal = snap[key] ?? null;
    const newVal = current[key] ?? null;
    if (origVal !== newVal && newVal !== null) {
      diff[key] = newVal;
    }
  }
  return diff;
}

async function submitPetForm(mode) {
  clearFormErrors(els.petForm, "data-pet-error");

  const editId = els.petEditId.value.trim();
  const isEdit = editId !== "";
  const isPatch = mode === "PATCH" && isEdit;

  let payload;
  if (isPatch) {
    payload = buildChangedPetPatchPayload();
    if (Object.keys(payload).length === 0) {
      setBanner(els.petFormStatus, "empty", "No fields were changed. Modify at least one field before sending PATCH.");
      return;
    }
  } else {
    payload = buildFullPetPayload();
    if (payload.age !== null && Number.isNaN(payload.age)) {
      renderFieldErrors(els.petForm, "data-pet-error", [{ field: "age", message: "Age must be a valid integer." }]);
      setBanner(els.petFormStatus, "error", "Please fix the highlighted fields.");
      return;
    }
  }

  const originalPatchText = els.petPatchBtn.textContent;
  els.petSubmitBtn.disabled = true;
  els.petPatchBtn.disabled = true;
  if (isPatch) els.petPatchBtn.textContent = "Patching...";
  else els.petSubmitBtn.textContent = "Saving...";
  setBanner(els.petFormStatus, "loading", "Sending authenticated CSRF-protected request...");

  try {
    let saved;
    if (!isEdit) {
      saved = await postJson("/api/pets", payload);
      setBanner(els.petFormStatus, "success", `Created pet "${saved.name}" (ID #${saved.id}, Microchip ${saved.microchipNumber}).`);
    } else if (isPatch) {
      saved = await patchJson(`/api/pets/${encodeURIComponent(editId)}`, payload);
      setBanner(els.petFormStatus, "success", `Patched pet #${saved.id} (${Object.keys(payload).join(", ")} updated).`);
    } else {
      saved = await putJson(`/api/pets/${encodeURIComponent(editId)}`, payload);
      setBanner(els.petFormStatus, "success", `Replaced pet #${saved.id} ("${saved.name}") via PUT.`);
    }

    resetPetForm(false);
    await Promise.all([loadPets(), loadOwners(), loadSpeciesOptions(), loadBookingPetOptions()]);
    if (saved && saved.id) {
      els.lookupIdInput.value = String(saved.id);
      await loadPetDetail(saved.id);
    }
  } catch (error) {
    renderFieldErrors(els.petForm, "data-pet-error", error.fieldErrors);
    setBanner(els.petFormStatus, "error", formatErrorMessage(error));
  } finally {
    els.petSubmitBtn.disabled = false;
    els.petPatchBtn.disabled = false;
    els.petSubmitBtn.textContent = els.petEditId.value === "" ? "Create Pet (POST)" : "Update Pet (PUT)";
    els.petPatchBtn.textContent = originalPatchText;
  }
}

async function performDeletePet(pet) {
  setBanner(els.petsStatus, "loading", `Deleting pet "${pet.name}" (#${pet.id})...`);
  try {
    await deleteRequest(`/api/pets/${encodeURIComponent(pet.id)}`);
    if (String(els.petEditId.value) === String(pet.id)) resetPetForm(true);
    if (Number(state.selectedPetId) === Number(pet.id)) {
      state.selectedPetId = null;
      els.detailContainer.replaceChildren();
      setBanner(els.detailStatus, "", "");
    }
    await Promise.all([loadPets(), loadOwners(), loadSpeciesOptions(), loadBookingPetOptions()]);
    setBanner(els.petFormStatus, "success", `Deleted pet "${pet.name}" (#${pet.id}) — HTTP 204 No Content confirmed.`);
  } catch (error) {
    setBanner(els.petsStatus, "error", `Delete rejected for "${pet.name}" (#${pet.id}): ${formatErrorMessage(error)}`);
  }
}

/* ---------- Owners CRUD ---------- */

function populateOwnerDropdown(owners) {
  const prevValue = els.petOwnerSelect.value;
  els.petOwnerSelect.replaceChildren();

  const blankOpt = document.createElement("option");
  blankOpt.value = "";
  blankOpt.textContent = "-- Unassigned --";
  els.petOwnerSelect.appendChild(blankOpt);

  for (const owner of owners) {
    const opt = document.createElement("option");
    opt.value = String(owner.id);
    opt.textContent = `${owner.fullName} (${owner.email})`;
    els.petOwnerSelect.appendChild(opt);
  }
  if (prevValue && owners.some((o) => String(o.id) === prevValue)) {
    els.petOwnerSelect.value = prevValue;
  }
}

async function loadOwners() {
  setBanner(els.ownersStatus, "loading", "Loading registered owners...");
  els.ownersBody.replaceChildren();

  try {
    const owners = await getJson("/api/owners");
    if (!Array.isArray(owners)) throw new Error("Unexpected response: expected array of owners.");
    state.ownersCache = owners;
    populateOwnerDropdown(owners);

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

      if (isManager()) {
        const actionTd = document.createElement("td");
        const btnWrap = document.createElement("div");
        btnWrap.className = "row-actions";

        const editBtn = document.createElement("button");
        editBtn.type = "button";
        editBtn.className = "btn btn-outline-accent btn-small";
        editBtn.textContent = "Edit";
        editBtn.addEventListener("click", () => populateOwnerFormForEdit(owner));

        const deleteBtn = document.createElement("button");
        deleteBtn.type = "button";
        deleteBtn.className = "btn btn-danger btn-small";
        deleteBtn.textContent = "Delete";
        deleteBtn.addEventListener("click", () => {
          askDeleteConfirmation(
            "Delete Owner Record",
            `Are you sure you want to delete owner "${owner.fullName}" (ID #${owner.id})? Owners with registered pets are protected by 409 Conflict.`,
            () => performDeleteOwner(owner)
          );
        });

        btnWrap.append(editBtn, deleteBtn);
        actionTd.appendChild(btnWrap);
        tr.appendChild(actionTd);
      }

      els.ownersBody.appendChild(tr);
    }
  } catch (error) {
    els.ownersTableWrap.hidden = true;
    setBanner(els.ownersStatus, "error", `Failed to load owners: ${formatErrorMessage(error)}`);
  }
}

function populateOwnerFormForEdit(owner) {
  clearFormErrors(els.ownerForm, "data-owner-error");
  setBanner(els.ownerFormStatus, "", "");

  state.editingOwnerSnapshot = { ...owner };
  els.ownerEditId.value = String(owner.id);
  els.ownerFullName.value = owner.fullName ?? "";
  els.ownerPhone.value = owner.phone ?? "";
  els.ownerEmail.value = owner.email ?? "";

  els.ownerFormTitle.textContent = `Edit Owner #${owner.id} (${owner.fullName})`;
  els.ownerFormModeHint.textContent = `PUT /api/owners/${owner.id} (full) or PATCH (partial)`;
  els.ownerSubmitBtn.textContent = "Update Owner (PUT)";
  els.ownerPatchBtn.hidden = false;
  els.ownerFullName.focus();
}

function resetOwnerForm(clearBanner = true) {
  state.editingOwnerSnapshot = null;
  els.ownerEditId.value = "";
  els.ownerForm.reset();
  clearFormErrors(els.ownerForm, "data-owner-error");
  if (clearBanner) setBanner(els.ownerFormStatus, "", "");
  els.ownerFormTitle.textContent = "Register New Owner";
  els.ownerFormModeHint.textContent = "POST /api/owners (CLINIC_MANAGER)";
  els.ownerSubmitBtn.textContent = "Create Owner (POST)";
  els.ownerPatchBtn.hidden = true;
}

async function submitOwnerForm(mode) {
  clearFormErrors(els.ownerForm, "data-owner-error");

  const editId = els.ownerEditId.value.trim();
  const isEdit = editId !== "";
  const isPatch = mode === "PATCH" && isEdit;

  const fullPayload = {
    fullName: els.ownerFullName.value.trim(),
    phone: els.ownerPhone.value.trim(),
    email: els.ownerEmail.value.trim(),
  };

  let payload = fullPayload;
  if (isPatch) {
    const snap = state.editingOwnerSnapshot || {};
    payload = {};
    for (const key of ["fullName", "phone", "email"]) {
      if ((snap[key] ?? "") !== fullPayload[key]) {
        payload[key] = fullPayload[key];
      }
    }
    if (Object.keys(payload).length === 0) {
      setBanner(els.ownerFormStatus, "empty", "No owner fields changed. Edit at least one field before sending PATCH.");
      return;
    }
  }

  const originalPatchText = els.ownerPatchBtn.textContent;
  els.ownerSubmitBtn.disabled = true;
  els.ownerPatchBtn.disabled = true;
  if (isPatch) els.ownerPatchBtn.textContent = "Patching...";
  else els.ownerSubmitBtn.textContent = "Saving...";
  setBanner(els.ownerFormStatus, "loading", "Sending owner request...");

  try {
    let saved;
    if (!isEdit) {
      saved = await postJson("/api/owners", payload);
      setBanner(els.ownerFormStatus, "success", `Created owner "${saved.fullName}" (ID #${saved.id}).`);
    } else if (isPatch) {
      saved = await patchJson(`/api/owners/${encodeURIComponent(editId)}`, payload);
      setBanner(els.ownerFormStatus, "success", `Patched owner #${saved.id} (${Object.keys(payload).join(", ")} updated).`);
    } else {
      saved = await putJson(`/api/owners/${encodeURIComponent(editId)}`, payload);
      setBanner(els.ownerFormStatus, "success", `Replaced owner #${saved.id} ("${saved.fullName}") via PUT.`);
    }

    resetOwnerForm(false);
    await Promise.all([loadOwners(), loadPets()]);
  } catch (error) {
    renderFieldErrors(els.ownerForm, "data-owner-error", error.fieldErrors);
    setBanner(els.ownerFormStatus, "error", formatErrorMessage(error));
  } finally {
    els.ownerSubmitBtn.disabled = false;
    els.ownerPatchBtn.disabled = false;
    els.ownerSubmitBtn.textContent = els.ownerEditId.value === "" ? "Create Owner (POST)" : "Update Owner (PUT)";
    els.ownerPatchBtn.textContent = originalPatchText;
  }
}

async function performDeleteOwner(owner) {
  setBanner(els.ownersStatus, "loading", `Deleting owner "${owner.fullName}" (#${owner.id})...`);
  try {
    await deleteRequest(`/api/owners/${encodeURIComponent(owner.id)}`);
    if (String(els.ownerEditId.value) === String(owner.id)) resetOwnerForm(true);
    await Promise.all([loadOwners(), loadPets()]);
    setBanner(els.ownerFormStatus, "success", `Deleted owner "${owner.fullName}" (#${owner.id}) — HTTP 204 No Content confirmed.`);
  } catch (error) {
    setBanner(els.ownersStatus, "error", `Delete rejected for "${owner.fullName}" (#${owner.id}): ${formatErrorMessage(error)}`);
  }
}

/* ---------- Atomic Appointment Booking Workflow ---------- */

async function loadBookingPetOptions() {
  try {
    const page = await getJson("/api/pets?page=0&size=100&sort=id&direction=asc");
    const pets = page && Array.isArray(page.content) ? page.content : [];
    const prevVal = els.bookingPetSelect.value;
    els.bookingPetSelect.replaceChildren();

    const defaultOpt = document.createElement("option");
    defaultOpt.value = "";
    defaultOpt.textContent = "-- Select a pet --";
    els.bookingPetSelect.appendChild(defaultOpt);

    for (const pet of pets) {
      const opt = document.createElement("option");
      opt.value = String(pet.id);
      const ownerSuffix = pet.ownerName ? ` · Owner: ${pet.ownerName}` : "";
      opt.textContent = `#${pet.id} ${pet.name} (${pet.species}${ownerSuffix})`;
      els.bookingPetSelect.appendChild(opt);
    }
    if (prevVal && pets.some((p) => String(p.id) === prevVal)) {
      els.bookingPetSelect.value = prevVal;
    }
  } catch {
    // Error handled in main list
  }
}

async function loadVeterinarians() {
  setBanner(els.vetsStatus, "loading", "Loading clinic veterinarians...");
  els.vetsBody.replaceChildren();

  try {
    const vets = await getJson("/api/veterinarians");
    if (!Array.isArray(vets)) throw new Error("Unexpected response: expected array of veterinarians.");
    state.vetsCache = vets;

    const prevVetVal = els.bookingVetSelect.value;
    els.bookingVetSelect.replaceChildren();
    const defaultOpt = document.createElement("option");
    defaultOpt.value = "";
    defaultOpt.textContent = "-- Select a veterinarian --";
    els.bookingVetSelect.appendChild(defaultOpt);

    for (const vet of vets) {
      const opt = document.createElement("option");
      opt.value = String(vet.id);
      opt.textContent = `${vet.fullName} — ${vet.remainingSlots} slot(s) · PHP ${Number(vet.consultationFee).toFixed(2)}`;
      els.bookingVetSelect.appendChild(opt);
    }
    if (prevVetVal && vets.some((v) => String(v.id) === prevVetVal)) {
      els.bookingVetSelect.value = prevVetVal;
    }

    if (vets.length === 0) {
      els.vetsTableWrap.hidden = true;
      setBanner(els.vetsStatus, "empty", "No veterinarians available.");
      return;
    }

    els.vetsTableWrap.hidden = false;
    setBanner(els.vetsStatus, "", "");

    for (const vet of vets) {
      const tr = document.createElement("tr");
      tr.appendChild(createTextCell(String(vet.id)));
      tr.appendChild(createTextCell(vet.fullName));
      tr.appendChild(createTextCell(vet.licenseNumber, "code-pill"));
      tr.appendChild(createTextCell(vet.specialization));
      const slotClass = Number(vet.remainingSlots) > 0 ? "slot-pill" : "slot-pill slot-zero";
      tr.appendChild(createTextCell(`${vet.remainingSlots} remaining`, slotClass));
      tr.appendChild(createTextCell(`PHP ${Number(vet.consultationFee).toFixed(2)}`));
      els.vetsBody.appendChild(tr);
    }
  } catch (error) {
    els.vetsTableWrap.hidden = true;
    setBanner(els.vetsStatus, "error", `Failed to load veterinarians: ${formatErrorMessage(error)}`);
  }
}

async function loadAppointments() {
  setBanner(els.apptsStatus, "loading", "Loading scheduled appointments...");
  els.apptsBody.replaceChildren();

  try {
    const appts = await getJson("/api/appointments");
    if (!Array.isArray(appts)) throw new Error("Unexpected response: expected array of appointments.");

    if (appts.length === 0) {
      els.apptsTableWrap.hidden = true;
      setBanner(els.apptsStatus, "empty", "No appointments scheduled yet.");
      return;
    }

    els.apptsTableWrap.hidden = false;
    setBanner(els.apptsStatus, "", "");

    for (const appt of appts) {
      const tr = document.createElement("tr");
      tr.appendChild(createTextCell(String(appt.id)));
      tr.appendChild(createTextCell(String(appt.appointmentDate).replace("T", " "), "code-pill"));
      tr.appendChild(createTextCell(`${appt.petName} (${appt.ownerName})`));
      tr.appendChild(createTextCell(appt.veterinarianName));
      tr.appendChild(createTextCell(appt.reason));
      tr.appendChild(createTextCell(appt.status, "slot-pill"));
      tr.appendChild(createTextCell(`PHP ${Number(appt.consultationFee).toFixed(2)}`));
      els.apptsBody.appendChild(tr);
    }
  } catch (error) {
    els.apptsTableWrap.hidden = true;
    setBanner(els.apptsStatus, "error", `Failed to load appointments: ${formatErrorMessage(error)}`);
  }
}

async function submitBookingForm(event) {
  event.preventDefault();
  clearFormErrors(els.bookingForm, "data-booking-error");

  const petVal = els.bookingPetSelect.value.trim();
  const vetVal = els.bookingVetSelect.value.trim();
  const dateVal = els.bookingDatetime.value.trim();
  const reasonVal = els.bookingReason.value.trim();

  const payload = {
    petId: petVal === "" ? null : Number(petVal),
    veterinarianId: vetVal === "" ? null : Number(vetVal),
    appointmentDate: dateVal === "" ? null : dateVal.length === 16 ? `${dateVal}:00` : dateVal,
    reason: reasonVal,
  };

  els.bookingSubmitBtn.disabled = true;
  els.bookingSubmitBtn.textContent = "Booking atomically...";
  setBanner(els.bookingStatus, "loading", "Executing atomic transaction...");

  try {
    const booked = await postJson("/api/appointments/book", payload);
    setBanner(
      els.bookingStatus,
      "success",
      `Booked Appointment #${booked.id} for ${booked.petName} with ${booked.veterinarianName} (Server fee: PHP ${Number(booked.consultationFee).toFixed(2)}, remaining slots: ${booked.remainingSlotsAfterBooking}).`
    );
    els.bookingReason.value = "";
    await Promise.all([loadVeterinarians(), loadAppointments()]);
  } catch (error) {
    renderFieldErrors(els.bookingForm, "data-booking-error", error.fieldErrors);
    setBanner(els.bookingStatus, "error", formatErrorMessage(error));
    if (error.status === 409) {
      await loadVeterinarians();
    }
  } finally {
    els.bookingSubmitBtn.disabled = false;
    els.bookingSubmitBtn.textContent = "Book Appointment (Atomic)";
  }
}

/* ---------- Event Wiring & Initialization ---------- */

function applyInitialQueryParams() {
  const urlParams = new URLSearchParams(window.location.search);
  const tab = urlParams.get("tab");
  if (tab && els.tabPanels[tab]) switchTab(tab);
  const species = urlParams.get("species");
  if (species !== null) {
    state.species = species;
    els.speciesInput.value = species;
  }
  const sort = urlParams.get("sort");
  if (sort) {
    state.sort = sort;
    els.sortSelect.value = sort;
  }
  const direction = urlParams.get("direction");
  if (direction) {
    state.direction = direction;
    els.directionSelect.value = direction;
  }
  const size = urlParams.get("size");
  if (size && Number(size) > 0) {
    state.size = Number(size);
    els.sizeSelect.value = String(state.size);
  }
  state.initialPetId = urlParams.get("petId");
}

function wireEvents() {
  els.loginForm.addEventListener("submit", handleLoginSubmit);
  els.logoutBtn.addEventListener("click", handleLogout);

  for (let i = 0; i < els.tabButtons.length; i++) {
    const btn = els.tabButtons[i];
    btn.addEventListener("click", () => switchTab(btn.dataset.tab));
    btn.addEventListener("keydown", (event) => {
      if (event.key === "ArrowRight" || event.key === "ArrowLeft") {
        event.preventDefault();
        const delta = event.key === "ArrowRight" ? 1 : -1;
        const nextIndex = (i + delta + els.tabButtons.length) % els.tabButtons.length;
        const nextBtn = els.tabButtons[nextIndex];
        switchTab(nextBtn.dataset.tab);
        nextBtn.focus();
      }
    });
  }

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

  els.petForm.addEventListener("submit", (event) => {
    event.preventDefault();
    submitPetForm("SUBMIT");
  });
  els.petPatchBtn.addEventListener("click", () => submitPetForm("PATCH"));
  els.petCancelBtn.addEventListener("click", () => resetPetForm(true));

  els.ownerForm.addEventListener("submit", (event) => {
    event.preventDefault();
    submitOwnerForm("SUBMIT");
  });
  els.ownerPatchBtn.addEventListener("click", () => submitOwnerForm("PATCH"));
  els.ownerCancelBtn.addEventListener("click", () => resetOwnerForm(true));

  els.bookingForm.addEventListener("submit", submitBookingForm);
  els.bookingResetBtn.addEventListener("click", () => {
    els.bookingForm.reset();
    clearFormErrors(els.bookingForm, "data-booking-error");
    setBanner(els.bookingStatus, "", "");
  });

  els.confirmCancelBtn.addEventListener("click", () => {
    state.pendingConfirmAction = null;
    els.confirmDialog.close();
  });
  els.confirmProceedBtn.addEventListener("click", async () => {
    const action = state.pendingConfirmAction;
    state.pendingConfirmAction = null;
    els.confirmDialog.close();
    if (typeof action === "function") await action();
  });
}

async function init() {
  const targetOrigin = API_BASE || window.location.origin;
  els.apiOriginBadge.textContent = `API: ${targetOrigin}/api`;

  setUnauthorizedHandler((msg) => {
    showLoginScreen(msg || "Your session expired. Please sign in again.", "error");
  });

  wireEvents();
  applyInitialQueryParams();

  try {
    await refreshCsrfToken();
    const me = await getJson("/api/auth/me", { skipAuthRedirect: true });
    applyAuthenticatedShell(me);
    await loadAllWorkspaceData();
  } catch (error) {
    if (error.status === 401) {
      showLoginScreen("Please sign in with your clinic staff account to access the registry.", "loading");
    } else {
      showLoginScreen(formatErrorMessage(error), "error");
    }
  }
}

init();
