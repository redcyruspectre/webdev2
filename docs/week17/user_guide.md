# WEBDEV2 Week 17 (F5) — End-User Guide

**Application:** Veterinary Clinic Registry  
**Access URL:** `http://localhost:8080/` (or your deployed HTTPS origin)

---

## 1. User Roles & Capabilities

| Role | Intended Staff Member | Permitted Actions | Restricted Actions |
|---|---|---|---|
| **`STAFF_READER`** | Clinic Assistant / Front Desk Viewer | Sign in/out; browse, filter, sort, and paginate Pets; inspect single Pet details; view Registered Owners, Veterinarians, and Scheduled Appointments. | Cannot create, edit, patch, or delete Pets/Owners, and cannot book appointments (hidden in UI and rejected by backend with `403 Forbidden`). |
| **`CLINIC_MANAGER`** | Clinic Manager / Head Vet Staff | All `STAFF_READER` actions **plus** full Create/Edit/Patch/Delete on Pets and Owners, and atomic Appointment Booking. | Cannot delete an Owner who still owns pets (`409 Conflict`) or a Pet with scheduled appointments (`409 Conflict`). |

---

## 2. Signing In & Signing Out

1. Open the application URL in a modern browser. If you are not signed in (or your 30-minute session expires), the **Clinic Staff Sign In** card appears automatically.
2. Enter your assigned **Username** and **Password** and click **Sign In**.
   - Invalid credentials display a clear red `HTTP 401 — Invalid username or password.` banner while preserving your username.
3. Once authenticated, the top navigation bar displays your name, role pill (`CLINIC_MANAGER` or `STAFF_READER`), and the **Sign Out** button.
4. Click **Sign Out** when finished to immediately invalidate your server session.

---

## 3. Supported Screens & Workflows

### Tab 1 — Pets CRUD
- **Search, Filter & Sort:** Filter by **Species** (e.g., `Dog`, `Cat`, `Bird`, or `Reptile` to see the empty-state message), sort by `ID`, `Name`, `Species`, or `Breed`, choose page size (`3`, `5`, `10`, `20`), and click **Apply** (or **Reset**).
- **Inspect Pet Detail:** Click **Inspect** on any row or enter a numeric Pet ID in **Pet Detail Inspector** and click **Fetch**. Unknown IDs display a clear `404 Not Found` banner.
- **Register / Edit / Patch Pet (`CLINIC_MANAGER` only):**
  - Fill **Microchip**, **Pet Name**, **Species**, optional **Breed**, **Age**, and choose a **Registered Owner** from the live dropdown.
  - Click **Create Pet (POST)** to save. Validation errors appear inline beneath each invalid field while preserving your input so you can correct it.
  - Click **Edit** on any row to load its values into the form. Use **Update Pet (PUT)** to send a complete replacement, **Patch Changed Fields (PATCH)** to update only modified fields, or **Clear / Cancel** to exit edit mode without saving.
- **Delete Pet (`CLINIC_MANAGER` only):** Click **Delete** and confirm in the dialog. Pets with scheduled appointments are protected (`409 Conflict`).

### Tab 2 — Owners CRUD
- View all registered owners and their live registered pet counts.
- **`CLINIC_MANAGER` only:** Register new owners (`POST`), update full details (`PUT`), patch modified fields (`PATCH`), or delete an owner with `0` pets (`DELETE` with confirmation dialog). Deleting an owner who still owns pets is rejected with `409 Conflict`.

### Tab 3 — Atomic Booking Workflow
- **Clinic Veterinarians & Remaining Capacity** displays each veterinarian's live `remainingSlots` badge and authoritative server consultation fee.
- **Book Clinic Appointment (`CLINIC_MANAGER` only):** Select a **Pet**, select a **Veterinarian**, choose **Appointment Date & Time**, enter a **Visit Reason**, and click **Book Appointment (Atomic)**.
  - On success (`201 Created`), the veterinarian's remaining slots decrement by 1 and the new `SCHEDULED` appointment appears immediately with the server-assigned fee.
  - Attempting to double-book the same veterinarian and timestamp displays a `409 Conflict` rollback message while keeping the veterinarian's remaining slots unchanged.

### Keyboard Accessibility
- Use `Tab` to move across controls (visible amber focus rings highlight active controls) and `ArrowLeft` / `ArrowRight` while focused on the tab bar to switch between **Pets**, **Owners**, and **Atomic Booking**.
