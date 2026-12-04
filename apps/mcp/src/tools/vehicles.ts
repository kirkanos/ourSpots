import { v7 as uuidv7 } from 'uuid';
import type { McpServer } from '@modelcontextprotocol/sdk/server/mcp.js';
import { uuid, vehicleInputSchema, type VehicleDto } from '@ourspots/shared';
import { apiDelete, apiGet, apiPut } from '../client.js';
import { jsonResult, safe } from '../result.js';

export function registerVehicleTools(server: McpServer): void {
  server.registerTool(
    'list_vehicles',
    { title: 'Fahrzeuge auflisten', description: 'Listet die hinterlegten Fahrzeuge des Nutzers.' },
    safe(async () => jsonResult(await apiGet<VehicleDto[]>('/vehicles'))),
  );

  server.registerTool(
    'upsert_vehicle',
    {
      title: 'Fahrzeug anlegen/ändern',
      description:
        'Legt ein Fahrzeug an oder ändert es. Höhe, Breite, Länge, Gewicht und Verbrauch fließen in die Routenberechnung ein.',
      inputSchema: { id: uuid.optional(), ...vehicleInputSchema.shape },
    },
    safe(async ({ id, ...input }) => jsonResult(await apiPut<VehicleDto>(`/vehicles/${id ?? uuidv7()}`, input))),
  );

  server.registerTool(
    'delete_vehicle',
    { title: 'Fahrzeug löschen', description: 'Löscht ein Fahrzeug.', inputSchema: { id: uuid } },
    safe(async ({ id }) => {
      await apiDelete(`/vehicles/${id}`);
      return jsonResult({ deleted: id });
    }),
  );
}
