import type { McpServer } from '@modelcontextprotocol/sdk/server/mcp.js';
import { geocodeQuerySchema, reverseQuerySchema, type GeocodeResultDto } from '@ourspots/shared';
import { apiGet, buildQuery } from '../client.js';
import { jsonResult, safe } from '../result.js';

export function registerGeocodeTools(server: McpServer): void {
  server.registerTool(
    'geocode_search',
    {
      title: 'Adresse suchen',
      description: 'Sucht Koordinaten zu einer Adresse oder einem Ortsnamen (Nominatim/Photon).',
      inputSchema: geocodeQuerySchema.shape,
    },
    safe(async (query) => jsonResult(await apiGet<GeocodeResultDto[]>(`/geocode${buildQuery(query)}`))),
  );

  server.registerTool(
    'geocode_reverse',
    {
      title: 'Koordinaten auflösen',
      description: 'Sucht die wahrscheinlichste Adresse zu Koordinaten.',
      inputSchema: reverseQuerySchema.shape,
    },
    safe(async (query) =>
      jsonResult(await apiGet<GeocodeResultDto | null>(`/reverse${buildQuery(query)}`)),
    ),
  );
}
