/**
 * Minimal REST request helper for the Veterinary Clinic frontend.
 * No credentials or database secrets are ever placed in browser code.
 *
 * When served from Spring Boot on port 8080, relative paths ("") target the same origin.
 * When served from a separate local HTTP server (e.g., http://localhost:5500 or :3000),
 * requests target http://localhost:8080 using CORS configured in WebConfig.java.
 */
export const API_BASE =
  window.location.port === "8080" ? "" : "http://localhost:8080";

export class ApiError extends Error {
  constructor(message, status, payload = null) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.payload = payload;
  }
}

export async function getJson(path) {
  let response;
  try {
    response = await fetch(`${API_BASE}${path}`, {
      method: "GET",
      headers: {
        Accept: "application/json",
      },
    });
  } catch (networkError) {
    throw new ApiError(
      `Cannot reach backend API (${API_BASE || window.location.origin}). Check that Spring Boot is running.`,
      0,
      null
    );
  }

  const contentType = response.headers.get("content-type") || "";
  const isJson = contentType.includes("application/json");
  const body = isJson ? await response.json().catch(() => null) : null;

  if (!response.ok) {
    const serverMessage =
      body && typeof body.message === "string" && body.message.trim()
        ? body.message
        : `Request failed with HTTP ${response.status}`;
    throw new ApiError(serverMessage, response.status, body);
  }

  return body;
}
