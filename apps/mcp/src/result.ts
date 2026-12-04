import type { CallToolResult } from '@modelcontextprotocol/sdk/types.js';
import { ApiError } from './client.js';

export function jsonResult(data: unknown): CallToolResult {
  return { content: [{ type: 'text', text: JSON.stringify(data, null, 2) }] };
}

export function textResult(text: string): CallToolResult {
  return { content: [{ type: 'text', text }] };
}

/**
 * Kapselt einen Tool-Handler so, dass eine fehlgeschlagene API-Anfrage als
 * `isError`-Ergebnis bei Claude ankommt statt als Protokollfehler.
 */
export function safe<Args>(
  fn: (args: Args) => Promise<CallToolResult>,
): (args: Args) => Promise<CallToolResult> {
  return async (args: Args) => {
    try {
      return await fn(args);
    } catch (err) {
      const message =
        err instanceof ApiError
          ? `${err.message} (HTTP ${err.status})` +
            (err.issues?.length ? `: ${err.issues.map((i) => `${i.path}: ${i.message}`).join('; ')}` : '')
          : err instanceof Error
            ? err.message
            : String(err);
      return { content: [{ type: 'text', text: message }], isError: true };
    }
  };
}
