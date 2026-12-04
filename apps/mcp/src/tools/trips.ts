import { z } from 'zod';
import type { McpServer } from '@modelcontextprotocol/sdk/server/mcp.js';
import {
  stageInputSchema,
  tripInputSchema,
  tripMemberInputSchema,
  uuid,
  waypointInputSchema,
  type StageDto,
  type TripDto,
  type WaypointDto,
} from '@ourspots/shared';
import { apiDelete, apiGet, apiPost, apiPut } from '../client.js';
import { jsonResult, safe } from '../result.js';

export function registerTripTools(server: McpServer): void {
  server.registerTool(
    'list_trips',
    { title: 'Reisen auflisten', description: 'Listet alle Reisen, an denen der Nutzer beteiligt ist.' },
    safe(async () => jsonResult(await apiGet<TripDto[]>('/trips'))),
  );

  server.registerTool(
    'get_trip',
    { title: 'Reise abrufen', description: 'Liest eine einzelne Reise.', inputSchema: { id: uuid } },
    safe(async ({ id }) => jsonResult(await apiGet<TripDto>(`/trips/${id}`))),
  );

  server.registerTool(
    'create_trip',
    {
      title: 'Reise anlegen',
      description: 'Legt eine neue Reise an; die ID wird vom Server erzeugt.',
      inputSchema: tripInputSchema.shape,
    },
    safe(async (input) => jsonResult(await apiPost<TripDto>('/trips', input))),
  );

  server.registerTool(
    'update_trip',
    {
      title: 'Reise ändern',
      description:
        'Ändert eine bestehende Reise. Existiert die `id` noch nicht, wird darunter eine neue Reise angelegt.',
      inputSchema: { id: uuid, ...tripInputSchema.shape },
    },
    safe(async ({ id, ...input }) => jsonResult(await apiPut<TripDto>(`/trips/${id}`, input))),
  );

  server.registerTool(
    'delete_trip',
    { title: 'Reise löschen', description: 'Löscht eine Reise endgültig.', inputSchema: { id: uuid } },
    safe(async ({ id }) => {
      await apiDelete(`/trips/${id}`);
      return jsonResult({ deleted: id });
    }),
  );

  server.registerTool(
    'add_trip_member',
    {
      title: 'Mitreisenden einladen',
      description: 'Fügt der Reise einen Mitreisenden per E-Mail-Adresse hinzu.',
      inputSchema: { tripId: uuid, ...tripMemberInputSchema.shape },
    },
    safe(async ({ tripId, ...input }) => {
      await apiPost(`/trips/${tripId}/members`, input);
      return jsonResult({ added: input.email });
    }),
  );

  server.registerTool(
    'remove_trip_member',
    {
      title: 'Mitreisenden entfernen',
      description: 'Entfernt ein Mitglied aus der Reise.',
      inputSchema: { tripId: uuid, userId: z.string().min(1) },
    },
    safe(async ({ tripId, userId }) => {
      await apiDelete(`/trips/${tripId}/members/${userId}`);
      return jsonResult({ removed: userId });
    }),
  );

  server.registerTool(
    'get_stages',
    {
      title: 'Etappen abrufen',
      description: 'Listet die Etappen (Rastorte) einer Reise.',
      inputSchema: { tripId: uuid },
    },
    safe(async ({ tripId }) => jsonResult(await apiGet<StageDto[]>(`/trips/${tripId}/stages`))),
  );

  server.registerTool(
    'set_stages',
    {
      title: 'Etappen setzen',
      description:
        'Ersetzt alle Etappen der Reise durch die übergebene, sortierte Liste. Eine Etappe ohne `id` wird neu angelegt.',
      inputSchema: { tripId: uuid, stages: z.array(stageInputSchema).max(100) },
    },
    safe(async ({ tripId, stages }) =>
      jsonResult(await apiPut<StageDto[]>(`/trips/${tripId}/stages`, { stages })),
    ),
  );

  server.registerTool(
    'get_waypoints',
    {
      title: 'Wegpunkte abrufen',
      description: 'Listet die Wegpunkte einer Reise.',
      inputSchema: { tripId: uuid },
    },
    safe(async ({ tripId }) => jsonResult(await apiGet<WaypointDto[]>(`/trips/${tripId}/waypoints`))),
  );

  server.registerTool(
    'set_waypoints',
    {
      title: 'Wegpunkte setzen',
      description:
        'Ersetzt alle Wegpunkte der Reise durch die übergebene, sortierte Liste. Ein Wegpunkt ohne `id` wird neu angelegt.',
      inputSchema: { tripId: uuid, waypoints: z.array(waypointInputSchema).max(200) },
    },
    safe(async ({ tripId, waypoints }) =>
      jsonResult(await apiPut<WaypointDto[]>(`/trips/${tripId}/waypoints`, { waypoints })),
    ),
  );
}
