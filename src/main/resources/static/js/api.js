/**
 * Session- and CSRF-aware REST client helper (Week 17 / F5 Release).
 * - Defaults to same-origin ("") on any deployment host/port (HTTP/HTTPS, reverse proxy, :8080, :443).
 * - Targets http://localhost:8080 ONLY when served from a split local dev server (:3000 or :5500).
 * - Keeps CSRF tokens strictly in memory (never localStorage or sessionStorage).
 */
const LOCAL_DEV_SPLIT_PORTS = new Set(["3000", "5500"]);
const IS_LOCAL_SPLIT_DEV =
  LOCAL_DEV_SPLIT_PORTS.has(window.location.port) &&
  (window.location.hostname === "localhost" || window.location.hostname === "127.0.0.1");

export const API_BASE = IS_LOCAL_SPLIT_DEV ? "http://localhost:8080" : "";

let csrfCache = null;
let unauthorizedHandler = null;

export function setUnauthorizedHandler(handler) {
  unauthorizedHandler = handler;
}

export function clearCsrfCache() {
  csrfCache = null;
}

export class ApiError extends Error {
  constructor(message, status, details = null) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.details = details;
    this.fieldErrors =
      details && Array.isArray(details.errors) ? details.errors : [];
  }
}

export async function refreshCsrfToken() {
  const tokenData = await request("/api/auth/csrf", {
    method: "GET",
    skipAuthRedirect: true,
  });
  if (!tokenData || !tokenData.headerName || !tokenData.token) {
    throw new ApiError("Could not obtain CSRF token from server.", 0, null);
  }
  csrfCache = {
    headerName: tokenData.headerName,
    token: tokenData.token,
  };
  return csrfCache;
}

async function ensureCsrfToken() {
  if (csrfCache && csrfCache.token) {
    return csrfCache;
  }
  return refreshCsrfToken();
}

export async function request(path, options = {}) {
  const method = (options.method || "GET").toUpperCase();
  const isMutation = !["GET", "HEAD", "OPTIONS"].includes(method);

  const headers = {
    Accept: "application/json",
    ...(options.headers || {}),
  };

  if (isMutation) {
    const csrf = await ensureCsrfToken();
    headers[csrf.headerName] = csrf.token;
  }

  let response;
  try {
    response = await fetch(`${API_BASE}${path}`, {
      ...options,
      method,
      headers,
      credentials: API_BASE === "" ? "same-origin" : "include",
    });
  } catch {
    throw new ApiError(
      `Cannot reach backend API (${API_BASE || window.location.origin}). Start Spring Boot and retry — your input has been preserved.`,
      0,
      null
    );
  }

  if (response.status === 204) {
    return null;
  }

  const contentType = response.headers.get("content-type") || "";
  const isJson = contentType.includes("application/json");
  let body = null;

  if (isJson) {
    body = await response.json().catch(() => null);
  } else {
    // Never render arbitrary HTML error pages into the DOM
    await response.text().catch(() => "");
    body = null;
  }

  if (!response.ok) {
    const serverMessage =
      body && typeof body.message === "string" && body.message.trim()
        ? body.message
        : `Request failed (HTTP ${response.status})`;
    const err = new ApiError(serverMessage, response.status, body);

    if (response.status === 401 && !options.skipAuthRedirect && typeof unauthorizedHandler === "function") {
      clearCsrfCache();
      unauthorizedHandler(err.message);
    }
    throw err;
  }

  return body;
}

export function getJson(path, options = {}) {
  return request(path, { ...options, method: "GET" });
}

export function postJson(path, payload, options = {}) {
  return request(path, {
    ...options,
    method: "POST",
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
    body: JSON.stringify(payload),
  });
}

export function putJson(path, payload, options = {}) {
  return request(path, {
    ...options,
    method: "PUT",
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
    body: JSON.stringify(payload),
  });
}

export function patchJson(path, payload, options = {}) {
  return request(path, {
    ...options,
    method: "PATCH",
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
    body: JSON.stringify(payload),
  });
}

export function deleteRequest(path, options = {}) {
  return request(path, { ...options, method: "DELETE" });
}
