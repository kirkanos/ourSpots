import { v7 as uuidv7 } from 'uuid';
import type { McpServer } from '@modelcontextprotocol/sdk/server/mcp.js';
import {
  diaryEntryInputSchema,
  expenseInputSchema,
  fuelLogInputSchema,
  uuid,
  type DiaryEntryDto,
  type ExpenseDto,
  type FuelLogDto,
  type TripStatsDto,
} from '@ourspots/shared';
import { apiDelete, apiGet, apiPut } from '../client.js';
import { jsonResult, safe } from '../result.js';

export function registerJournalTools(server: McpServer): void {
  // --- Tagebuch --------------------------------------------------------------

  server.registerTool(
    'list_diary_entries',
    {
      title: 'Tagebuch auflisten',
      description: 'Listet die Tagebucheinträge einer Reise.',
      inputSchema: { tripId: uuid },
    },
    safe(async ({ tripId }) => jsonResult(await apiGet<DiaryEntryDto[]>(`/trips/${tripId}/diary`))),
  );

  server.registerTool(
    'upsert_diary_entry',
    {
      title: 'Tagebucheintrag anlegen/ändern',
      description: 'Legt einen Tagebucheintrag an oder ändert ihn.',
      inputSchema: { tripId: uuid, id: uuid.optional(), ...diaryEntryInputSchema.shape },
    },
    safe(async ({ tripId, id, ...input }) =>
      jsonResult(await apiPut<DiaryEntryDto>(`/trips/${tripId}/diary/${id ?? uuidv7()}`, input)),
    ),
  );

  server.registerTool(
    'delete_diary_entry',
    {
      title: 'Tagebucheintrag löschen',
      description: 'Löscht einen Tagebucheintrag.',
      inputSchema: { tripId: uuid, id: uuid },
    },
    safe(async ({ tripId, id }) => {
      await apiDelete(`/trips/${tripId}/diary/${id}`);
      return jsonResult({ deleted: id });
    }),
  );

  // --- Tankungen ---------------------------------------------------------------

  server.registerTool(
    'list_fuel_logs',
    {
      title: 'Tankungen auflisten',
      description: 'Listet die Tankungen einer Reise.',
      inputSchema: { tripId: uuid },
    },
    safe(async ({ tripId }) => jsonResult(await apiGet<FuelLogDto[]>(`/trips/${tripId}/fuel`))),
  );

  server.registerTool(
    'upsert_fuel_log',
    {
      title: 'Tankung anlegen/ändern',
      description:
        'Legt eine Tankung an oder ändert sie. Nur Volltankungen erlauben eine korrekte Verbrauchsrechnung.',
      inputSchema: { tripId: uuid, id: uuid.optional(), ...fuelLogInputSchema.shape },
    },
    safe(async ({ tripId, id, ...input }) =>
      jsonResult(await apiPut<FuelLogDto>(`/trips/${tripId}/fuel/${id ?? uuidv7()}`, input)),
    ),
  );

  server.registerTool(
    'delete_fuel_log',
    {
      title: 'Tankung löschen',
      description: 'Löscht eine Tankung.',
      inputSchema: { tripId: uuid, id: uuid },
    },
    safe(async ({ tripId, id }) => {
      await apiDelete(`/trips/${tripId}/fuel/${id}`);
      return jsonResult({ deleted: id });
    }),
  );

  // --- Ausgaben -----------------------------------------------------------------

  server.registerTool(
    'list_expenses',
    {
      title: 'Ausgaben auflisten',
      description: 'Listet die sonstigen Ausgaben einer Reise.',
      inputSchema: { tripId: uuid },
    },
    safe(async ({ tripId }) => jsonResult(await apiGet<ExpenseDto[]>(`/trips/${tripId}/expenses`))),
  );

  server.registerTool(
    'upsert_expense',
    {
      title: 'Ausgabe anlegen/ändern',
      description: 'Legt eine Ausgabe an oder ändert sie.',
      inputSchema: { tripId: uuid, id: uuid.optional(), ...expenseInputSchema.shape },
    },
    safe(async ({ tripId, id, ...input }) =>
      jsonResult(await apiPut<ExpenseDto>(`/trips/${tripId}/expenses/${id ?? uuidv7()}`, input)),
    ),
  );

  server.registerTool(
    'delete_expense',
    {
      title: 'Ausgabe löschen',
      description: 'Löscht eine Ausgabe.',
      inputSchema: { tripId: uuid, id: uuid },
    },
    safe(async ({ tripId, id }) => {
      await apiDelete(`/trips/${tripId}/expenses/${id}`);
      return jsonResult({ deleted: id });
    }),
  );

  // --- Auswertung -----------------------------------------------------------

  server.registerTool(
    'get_trip_stats',
    {
      title: 'Reiseauswertung',
      description: 'Kosten, Strecke und Verbrauch einer Reise, zusammengefasst.',
      inputSchema: { tripId: uuid },
    },
    safe(async ({ tripId }) => jsonResult(await apiGet<TripStatsDto>(`/trips/${tripId}/stats`))),
  );
}
