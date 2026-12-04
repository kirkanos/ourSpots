import { v7 as uuidv7 } from 'uuid';
import type { McpServer } from '@modelcontextprotocol/sdk/server/mcp.js';
import { spotInputSchema, spotQuerySchema, uuid, type PagedResult, type SpotDto } from '@ourspots/shared';
import { apiDelete, apiGet, apiPut, buildQuery } from '../client.js';
import { jsonResult, safe } from '../result.js';

export function registerSpotTools(server: McpServer): void {
  server.registerTool(
    'list_spots',
    {
      title: 'Stellplätze suchen',
      description:
        'Durchsucht Stellplätze nach Volltext, Reise, Typ, Bewertung, Preis, Ausstattung, Zeitraum oder Umkreis.',
      inputSchema: spotQuerySchema.shape,
    },
    safe(async (query) => jsonResult(await apiGet<PagedResult<SpotDto>>(`/spots${buildQuery(query)}`))),
  );

  server.registerTool(
    'get_spot',
    {
      title: 'Stellplatz abrufen',
      description: 'Liest einen einzelnen Stellplatz anhand seiner ID.',
      inputSchema: { id: uuid },
    },
    safe(async ({ id }) => jsonResult(await apiGet<SpotDto>(`/spots/${id}`))),
  );

  server.registerTool(
    'upsert_spot',
    {
      title: 'Stellplatz anlegen/ändern',
      description:
        'Legt einen Stellplatz an oder ändert ihn. Ohne `id` wird eine neue erzeugt und der Stellplatz neu angelegt.',
      inputSchema: { id: uuid.optional(), ...spotInputSchema.shape },
    },
    safe(async ({ id, ...input }) => jsonResult(await apiPut<SpotDto>(`/spots/${id ?? uuidv7()}`, input))),
  );

  server.registerTool(
    'delete_spot',
    {
      title: 'Stellplatz löschen',
      description: 'Löscht einen Stellplatz endgültig.',
      inputSchema: { id: uuid },
    },
    safe(async ({ id }) => {
      await apiDelete(`/spots/${id}`);
      return jsonResult({ deleted: id });
    }),
  );
}
