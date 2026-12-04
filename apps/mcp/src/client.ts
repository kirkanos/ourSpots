/**
 * Duenner HTTP-Client gegen die OurSpots-API. Authentifiziert wird mit einem
 * persoenlichen Zugriffstoken (`Authorization: Bearer`), den sich der Nutzer
 * ueber die Web-Oberflaeche erzeugt (Einstellungen -> API-Zugriff) -- dieser
 * Server sieht nie ein Authelia-Passwort.
 */

function requireEnv(name: string): string {
  const value = process.env[name];
  if (!value) {
    throw new Error(
      `Umgebungsvariable ${name} fehlt. Siehe apps/mcp/README.md fuer die Einrichtung.`,
    );
  }
  return value;
}

const BASE_URL = requireEnv('OURSPOTS_API_URL').replace(/\/$/, '');
const TOKEN = requireEnv('OURSPOTS_API_TOKEN');

export class ApiError extends Error {
  constructor(
    readonly status: number,
    message: string,
    readonly issues?: { path: string; message: string }[],
  ) {
    super(message);
    this.name = 'ApiError';
  }
}

function safeJson(text: string): unknown {
  try {
    return JSON.parse(text);
  } catch {
    return undefined;
  }
}

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const isForm = init.body instanceof FormData;
  const response = await fetch(`${BASE_URL}${path}`, {
    ...init,
    headers: {
      ...(isForm ? {} : { 'Content-Type': 'application/json' }),
      Authorization: `Bearer ${TOKEN}`,
      ...init.headers,
    },
  });

  if (response.status === 204) return undefined as T;

  const text = await response.text();
  const payload = text ? safeJson(text) : undefined;

  if (!response.ok) {
    const body = payload && typeof payload === 'object' ? (payload as Record<string, unknown>) : undefined;
    const message =
      (typeof body?.message === 'string' && body.message) ||
      text ||
      `Die Anfrage ist fehlgeschlagen (${response.status})`;
    const issues = Array.isArray(body?.issues)
      ? (body.issues as { path: string; message: string }[])
      : undefined;
    throw new ApiError(response.status, message, issues);
  }

  return (payload ?? (text as unknown)) as T;
}

export const apiGet = <T>(path: string): Promise<T> => request<T>(path);

export const apiPost = <T>(path: string, body?: unknown): Promise<T> =>
  request<T>(path, { method: 'POST', body: body === undefined ? undefined : JSON.stringify(body) });

export const apiPut = <T>(path: string, body?: unknown): Promise<T> =>
  request<T>(path, { method: 'PUT', body: body === undefined ? undefined : JSON.stringify(body) });

export const apiDelete = <T>(path: string): Promise<T> => request<T>(path, { method: 'DELETE' });

export const apiPostForm = <T>(path: string, form: FormData): Promise<T> =>
  request<T>(path, { method: 'POST', body: form });

/** Fuer Endpunkte, die keine JSON-Antwort liefern (z. B. GPX/KML-Export). */
export async function apiGetText(path: string): Promise<{ text: string; contentType: string | null }> {
  const response = await fetch(`${BASE_URL}${path}`, {
    headers: { Authorization: `Bearer ${TOKEN}` },
  });
  if (!response.ok) {
    throw new ApiError(response.status, `Die Anfrage ist fehlgeschlagen (${response.status})`);
  }
  return { text: await response.text(), contentType: response.headers.get('content-type') };
}

/** Fuer Binaerdaten (Fotos). */
export async function apiGetBinary(
  path: string,
): Promise<{ bytes: Buffer; contentType: string | null }> {
  const response = await fetch(`${BASE_URL}${path}`, {
    headers: { Authorization: `Bearer ${TOKEN}` },
  });
  if (!response.ok) {
    throw new ApiError(response.status, `Die Anfrage ist fehlgeschlagen (${response.status})`);
  }
  const buffer = Buffer.from(await response.arrayBuffer());
  return { bytes: buffer, contentType: response.headers.get('content-type') };
}

export function buildQuery(params: Record<string, unknown>): string {
  const search = new URLSearchParams();
  for (const [key, value] of Object.entries(params)) {
    if (value === undefined || value === null || value === '') continue;
    if (Array.isArray(value)) {
      for (const item of value) search.append(key, String(item));
    } else {
      search.set(key, String(value));
    }
  }
  const qs = search.toString();
  return qs ? `?${qs}` : '';
}
