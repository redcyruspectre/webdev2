/**
 * Generic REST client helper for the Veterinary Clinic frontend (Week 14 / F2).
 * Handles JSON payloads, 204 No Content responses, structured ErrorResponse payloads,
 * field-level validation errors, non-JSON error fallbacks, and network failures.
 * No credentials or database secrets exist in browser code.
 */
export const API_BASE =
  window.location.port === "8080" ? "" : "http://localhost:8080";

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

export async function request(path, options = {}) {
  const headers = {
    Accept: "application/json",
    ...(options.headers || {}),
  };

  let response;
  try {
    response = await fetch(`${API_BASE}${path}`, {
      ...options,
      headers,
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
    // Do not render arbitrary HTML server pages into the UI; keep only safe fallback text.
    await response.text().catch(() => "");
    body = null;
  }

  if (!response.ok) {
    const serverMessage =
      body && typeof body.message === "string" && body.message.trim()
        ? body.message
        : `Request failed (HTTP ${response.status})`;
    throw new ApiError(serverMessage, response.status, body);
  }

  return body;
}

export function getJson(path) {
  return request(path, { method: "GET" });
}

export function postJson(path, payload) {
  return request(path, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
}

export function putJson(path, payload) {
  return request(path, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
}

export function patchJson(path, payload) {
  return request(path, {
    method: "PATCH",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
}

export function deleteRequest(path) {
  return request(path, { method: "DELETE" });
}
