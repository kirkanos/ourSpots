import type { McpServer } from '@modelcontextprotocol/sdk/server/mcp.js';
import {
  optimizeOptionsSchema,
  routeOptionsSchema,
  uuid,
  type OptimizeResultDto,
  type TripRouteDto,
} from '@ourspots/shared';
import { apiGet, apiPost } from '../client.js';
import { jsonResult, safe } from '../result.js';

export function registerRoutingTools(server: McpServer): void {
  server.registerTool(
    'routing_status',
    {
      title: 'Routing-Status',
      description: 'Ob auf diesem Server ein Routing-Schlüssel (OpenRouteService) konfiguriert ist.',
    },
    safe(async () => jsonResult(await apiGet<{ configured: boolean }>('/routing/status'))),
  );

  server.registerTool(
    'route_trip',
    {
      title: 'Route berechnen',
      description:
        'Berechnet die Route einer Reise (oder einer einzelnen Etappe), unter Berücksichtigung des hinterlegten Fahrzeugs.',
      inputSchema: { tripId: uuid, ...routeOptionsSchema.shape },
    },
    safe(async ({ tripId, ...options }) =>
      jsonResult(await apiPost<TripRouteDto>(`/trips/${tripId}/route`, options)),
    ),
  );

  server.registerTool(
    'optimize_route',
    {
      title: 'Reihenfolge optimieren',
      description:
        'Schlägt eine günstigere Reihenfolge der Etappen oder Wegpunkte vor. Muss separat übernommen werden (set_stages/set_waypoints).',
      inputSchema: { tripId: uuid, ...optimizeOptionsSchema.shape },
    },
    safe(async ({ tripId, ...options }) =>
      jsonResult(await apiPost<OptimizeResultDto>(`/trips/${tripId}/route/optimize`, options)),
    ),
  );
}
